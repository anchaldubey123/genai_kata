package com.officesupply;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.officesupply.controller.SupplyRequestApiController;
import com.officesupply.dto.RejectRequestDTO;
import com.officesupply.dto.SupplyRequestCreateDTO;
import com.officesupply.dto.SupplyRequestResponseDTO;
import com.officesupply.exception.InsufficientStockException;
import com.officesupply.exception.InvalidRequestStateException;
import com.officesupply.exception.ResourceNotFoundException;
import com.officesupply.exception.GlobalExceptionHandler;
import com.officesupply.model.RequestStatus;
import com.officesupply.model.Role;
import com.officesupply.model.User;
import com.officesupply.service.CustomUserDetailsService;
import com.officesupply.service.SupplyRequestService;
import com.officesupply.service.UserService;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SupplyRequestApiController.class)
@DisplayName("SupplyRequestApiController Tests")
class SupplyRequestApiControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @MockBean private SupplyRequestService requestService;
    @MockBean private UserService userService;
    @MockBean private CustomUserDetailsService customUserDetailsService;

    private User employee;
    private User admin;

    @BeforeEach
    void setUp() {
        employee = new User("john", "encoded", Role.ROLE_EMPLOYEE, "John Doe", "john@company.com");
        employee.setId(2L); employee.setCreatedAt(LocalDateTime.now());

        admin = new User("admin", "encoded", Role.ROLE_ADMIN, "Admin", "admin@company.com");
        admin.setId(1L); admin.setCreatedAt(LocalDateTime.now());
    }

    private SupplyRequestResponseDTO buildResponseDTO(Long id, String item, int qty, RequestStatus status) {
        SupplyRequestResponseDTO dto = new SupplyRequestResponseDTO();
        dto.setId(id); dto.setItemName(item); dto.setQuantity(qty); dto.setStatus(status);
        dto.setEmployeeName("John Doe"); dto.setEmployeeUsername("john");
        dto.setCreatedAt(LocalDateTime.now()); dto.setUpdatedAt(LocalDateTime.now());
        return dto;
    }

    @Nested @DisplayName("POST /api/requests")
    class CreateTests {

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("201 for valid request")
        void create_valid_returns201() throws Exception {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Notebooks", 10, "Workshop");
            SupplyRequestResponseDTO response = buildResponseDTO(1L, "Notebooks", 10, RequestStatus.PENDING);

            when(userService.getByUsername("john")).thenReturn(employee);
            when(requestService.createRequest(any(), any())).thenReturn(response);

            mockMvc.perform(post("/api/requests").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.itemName").value("Notebooks"))
                    .andExpect(jsonPath("$.status").value("PENDING"));
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("400 for blank itemName")
        void create_blankItem_returns400() throws Exception {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("", 10, null);

            mockMvc.perform(post("/api/requests").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("400 for zero quantity")
        void create_zeroQty_returns400() throws Exception {
            SupplyRequestCreateDTO dto = new SupplyRequestCreateDTO("Pens", 0, null);

            mockMvc.perform(post("/api/requests").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested @DisplayName("GET /api/requests")
    class GetTests {

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee gets own requests")
        void get_asEmployee_returnsOwn() throws Exception {
            when(userService.getByUsername("john")).thenReturn(employee);
            when(requestService.getRequestsByEmployee(employee))
                    .thenReturn(List.of(buildResponseDTO(1L, "Pens", 5, RequestStatus.PENDING)));

            mockMvc.perform(get("/api/requests"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].itemName").value("Pens"));
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin gets all requests")
        void get_asAdmin_returnsAll() throws Exception {
            when(userService.getByUsername("admin")).thenReturn(admin);
            when(requestService.getAllRequests(null))
                    .thenReturn(List.of(buildResponseDTO(1L, "Pens", 5, RequestStatus.PENDING)));

            mockMvc.perform(get("/api/requests"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray());
        }
    }

    @Nested @DisplayName("PUT /api/requests/{id}/approve")
    class ApproveTests {

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("200 for valid approval")
        void approve_asAdmin_returns200() throws Exception {
            when(userService.getByUsername("admin")).thenReturn(admin);
            when(requestService.approveRequest(eq(1L), any()))
                    .thenReturn(buildResponseDTO(1L, "Pens", 5, RequestStatus.APPROVED));

            mockMvc.perform(put("/api/requests/1/approve").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("APPROVED"));
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("403 when employee tries approve")
        void approve_asEmployee_returns403() throws Exception {
            mockMvc.perform(put("/api/requests/1/approve").with(csrf()))
                    .andExpect(status().isForbidden());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("404 for non-existent request")
        void approve_notFound_returns404() throws Exception {
            when(userService.getByUsername("admin")).thenReturn(admin);
            when(requestService.approveRequest(eq(999L), any()))
                    .thenThrow(new ResourceNotFoundException("Not found"));

            mockMvc.perform(put("/api/requests/999/approve").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isNotFound());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("409 for insufficient stock")
        void approve_insufficientStock_returns409() throws Exception {
            when(userService.getByUsername("admin")).thenReturn(admin);
            when(requestService.approveRequest(eq(1L), any()))
                    .thenThrow(new InsufficientStockException("Pens", 3, 5));

            mockMvc.perform(put("/api/requests/1/approve").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isConflict());
        }
    }

    @Nested @DisplayName("PUT /api/requests/{id}/reject")
    class RejectTests {

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("200 for rejection with reason")
        void reject_withReason_returns200() throws Exception {
            RejectRequestDTO dto = new RejectRequestDTO("Budget issue");
            when(userService.getByUsername("admin")).thenReturn(admin);
            when(requestService.rejectRequest(eq(1L), any(), any()))
                    .thenReturn(buildResponseDTO(1L, "Pens", 5, RequestStatus.REJECTED));

            mockMvc.perform(put("/api/requests/1/reject").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(dto)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("REJECTED"));
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("403 when employee tries reject")
        void reject_asEmployee_returns403() throws Exception {
            mockMvc.perform(put("/api/requests/1/reject").with(csrf())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content("{}"))
                    .andExpect(status().isForbidden());
        }
    }

    @Nested @DisplayName("Unauthenticated")
    class AuthTests {

        @Test @WithAnonymousUser
        @DisplayName("401 for unauthenticated GET")
        void get_noAuth_returns401() throws Exception {
            mockMvc.perform(get("/api/requests")).andExpect(status().isUnauthorized());
        }

        @Test @WithAnonymousUser
        @DisplayName("401 for unauthenticated approve")
        void approve_noAuth_returns401() throws Exception {
            mockMvc.perform(put("/api/requests/1/approve").with(csrf()))
                    .andExpect(status().isUnauthorized());
        }
    }
}
