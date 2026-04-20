package com.officesupply;

import com.officesupply.controller.InventoryApiController;
import com.officesupply.dto.InventoryItemDTO;
import com.officesupply.service.CustomUserDetailsService;
import com.officesupply.service.InventoryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.*;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(InventoryApiController.class)
@DisplayName("InventoryApiController Tests")
class InventoryApiControllerTest {

    @Autowired private MockMvc mockMvc;
    @MockBean private InventoryService inventoryService;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private InventoryItemDTO buildDTO(Long id, String name, int qty, int reorder) {
        InventoryItemDTO dto = new InventoryItemDTO();
        dto.setId(id); dto.setItemName(name); dto.setQuantity(qty);
        dto.setReorderLevel(reorder); dto.setLowStock(qty <= reorder);
        dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }

    @Nested @DisplayName("GET /api/inventory")
    class GetAllTests {

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin gets all inventory items")
        void getAll_asAdmin_returns200() throws Exception {
            when(inventoryService.getAllItems()).thenReturn(List.of(
                    buildDTO(1L, "Pens", 100, 50), buildDTO(2L, "Notebooks", 50, 30)));

            mockMvc.perform(get("/api/inventory").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].itemName").value("Pens"));
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Returns empty list when no items")
        void getAll_empty_returns200() throws Exception {
            when(inventoryService.getAllItems()).thenReturn(Collections.emptyList());

            mockMvc.perform(get("/api/inventory").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee gets 403")
        void getAll_asEmployee_returns403() throws Exception {
            mockMvc.perform(get("/api/inventory")).andExpect(status().isForbidden());
        }

        @Test @WithAnonymousUser
        @DisplayName("Unauthenticated gets 401")
        void getAll_noAuth_returns401() throws Exception {
            mockMvc.perform(get("/api/inventory")).andExpect(status().isUnauthorized());
        }
    }

    @Nested @DisplayName("GET /api/inventory/{id}")
    class GetByIdTests {

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin gets item by ID")
        void getById_asAdmin_returns200() throws Exception {
            when(inventoryService.getItemById(1L)).thenReturn(Optional.of(buildDTO(1L, "Pens", 100, 50)));

            mockMvc.perform(get("/api/inventory/1").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.itemName").value("Pens"));
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("404 for non-existent item")
        void getById_notFound_returns404() throws Exception {
            when(inventoryService.getItemById(999L)).thenReturn(Optional.empty());

            mockMvc.perform(get("/api/inventory/999").contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee gets 403")
        void getById_asEmployee_returns403() throws Exception {
            mockMvc.perform(get("/api/inventory/1")).andExpect(status().isForbidden());
        }
    }
}
