package com.officesupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.dto.RejectRequestDTO;
import com.officesupply.dto.SupplyRequestCreateDTO;
import com.officesupply.model.*;
import com.officesupply.repository.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@DisplayName("Full Integration Tests")
class SupplyRequestIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private InventoryItemRepository inventoryRepository;
    @Autowired private SupplyRequestRepository requestRepository;

    @Nested @DisplayName("Pre-seeded Data")
    class SeededDataTests {

        @Test @DisplayName("Admin user exists")
        void adminExists() {
            assertThat(userRepository.findByUsername("admin")).isPresent();
            assertThat(userRepository.findByUsername("admin").get().getRole()).isEqualTo(Role.ROLE_ADMIN);
        }

        @Test @DisplayName("Employee users exist")
        void employeesExist() {
            assertThat(userRepository.findByUsername("john")).isPresent();
            assertThat(userRepository.findByUsername("jane")).isPresent();
        }

        @Test @DisplayName("Inventory items seeded")
        void inventorySeeded() {
            assertThat(inventoryRepository.findByItemNameIgnoreCase("Pens")).isPresent();
            assertThat(inventoryRepository.findByItemNameIgnoreCase("Notebooks")).isPresent();
            assertThat(inventoryRepository.findByItemNameIgnoreCase("Pens").get().getQuantity()).isEqualTo(100);
        }
    }

    @Nested @DisplayName("Full Approval Flow")
    class ApprovalFlowTests {

        @Test @DisplayName("Submit → Approve → Inventory reduced")
        void fullApprovalFlow() throws Exception {
            int initialStock = inventoryRepository.findByItemNameIgnoreCase("Pens").orElseThrow().getQuantity();

            // Employee submits
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Pens", 10, "Project docs");
            MvcResult result = mockMvc.perform(post("/api/requests")
                    .with(csrf()).with(user("john").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.status").value("PENDING"))
                    .andReturn();

            Long requestId = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

            // Admin approves
            mockMvc.perform(put("/api/requests/" + requestId + "/approve")
                    .with(csrf()).with(user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"));

            // Verify inventory reduced
            assertThat(inventoryRepository.findByItemNameIgnoreCase("Pens").get().getQuantity())
                    .isEqualTo(initialStock - 10);
        }

        @Test @DisplayName("Insufficient stock → 409 Conflict")
        void insufficientStock_returns409() throws Exception {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Staplers", 9999, null);
            MvcResult result = mockMvc.perform(post("/api/requests")
                    .with(csrf()).with(user("john").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated()).andReturn();

            Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

            mockMvc.perform(put("/api/requests/" + id + "/approve")
                    .with(csrf()).with(user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isConflict());
        }
    }

    @Nested @DisplayName("Full Rejection Flow")
    class RejectionFlowTests {

        @Test @DisplayName("Submit → Reject → Inventory unchanged")
        void fullRejectionFlow() throws Exception {
            int initialStock = inventoryRepository.findByItemNameIgnoreCase("Pens").orElseThrow().getQuantity();

            SupplyRequestCreateDTO createDto = new SupplyRequestCreateDTO("Pens", 25, "Marketing");
            MvcResult result = mockMvc.perform(post("/api/requests")
                    .with(csrf()).with(user("jane").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(createDto)))
                    .andExpect(status().isCreated()).andReturn();

            Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

            RejectRequestDTO rejectDto = new RejectRequestDTO("Budget constraints");
            mockMvc.perform(put("/api/requests/" + id + "/reject")
                    .with(csrf()).with(user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(rejectDto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("REJECTED"))
                    .andExpect(jsonPath("$.rejectionReason").value("Budget constraints"));

            // Inventory unchanged
            assertThat(inventoryRepository.findByItemNameIgnoreCase("Pens").get().getQuantity())
                    .isEqualTo(initialStock);
        }
    }

    @Nested @DisplayName("Double-action Prevention")
    class DoubleActionTests {

        @Test @DisplayName("Cannot approve already approved request")
        void cannotDoubleApprove() throws Exception {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Pens", 5, null);
            MvcResult result = mockMvc.perform(post("/api/requests")
                    .with(csrf()).with(user("john").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_EMPLOYEE")))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated()).andReturn();

            Long id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();

            // First approve succeeds
            mockMvc.perform(put("/api/requests/" + id + "/approve")
                    .with(csrf()).with(user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk());

            // Second approve fails
            mockMvc.perform(put("/api/requests/" + id + "/approve")
                    .with(csrf()).with(user("admin").authorities(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN")))
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest());
        }
    }
}
