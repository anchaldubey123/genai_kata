package com.officesupply;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Security Configuration Tests")
class SecurityConfigTest {

    @Autowired private MockMvc mockMvc;

    @Nested @DisplayName("Unauthenticated Access")
    class UnauthTests {

        @Test @WithAnonymousUser @DisplayName("/admin/dashboard redirects to login")
        void adminDash_noAuth_redirects() throws Exception {
            mockMvc.perform(get("/admin/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }

        @Test @WithAnonymousUser @DisplayName("/employee/dashboard redirects to login")
        void empDash_noAuth_redirects() throws Exception {
            mockMvc.perform(get("/employee/dashboard"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }

        @Test @WithAnonymousUser @DisplayName("/admin/inventory redirects to login")
        void adminInv_noAuth_redirects() throws Exception {
            mockMvc.perform(get("/admin/inventory"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }

        @Test @WithAnonymousUser @DisplayName("/employee/requests redirects to login")
        void empReq_noAuth_redirects() throws Exception {
            mockMvc.perform(get("/employee/requests"))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrlPattern("**/login"));
        }
    }

    @Nested @DisplayName("Login Page")
    class LoginTests {

        @Test @WithAnonymousUser @DisplayName("Login page is public")
        void loginPage_accessible() throws Exception {
            mockMvc.perform(get("/login")).andExpect(status().isOk());
        }
    }

    @Nested @DisplayName("Admin Access")
    class AdminTests {

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin can access /admin/dashboard")
        void adminDash_asAdmin_ok() throws Exception {
            mockMvc.perform(get("/admin/dashboard")).andExpect(status().isOk());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin can access /admin/inventory")
        void adminInv_asAdmin_ok() throws Exception {
            mockMvc.perform(get("/admin/inventory")).andExpect(status().isOk());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin CANNOT access /employee/dashboard")
        void empDash_asAdmin_403() throws Exception {
            mockMvc.perform(get("/employee/dashboard")).andExpect(status().isForbidden());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin CANNOT access /employee/requests")
        void empReq_asAdmin_403() throws Exception {
            mockMvc.perform(get("/employee/requests")).andExpect(status().isForbidden());
        }
    }

    @Nested @DisplayName("Employee Access")
    class EmployeeTests {

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee can access /employee/dashboard")
        void empDash_asEmp_ok() throws Exception {
            mockMvc.perform(get("/employee/dashboard")).andExpect(status().isOk());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee can access /employee/requests")
        void empReq_asEmp_ok() throws Exception {
            mockMvc.perform(get("/employee/requests")).andExpect(status().isOk());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee can access /employee/requests/new")
        void empNew_asEmp_ok() throws Exception {
            mockMvc.perform(get("/employee/requests/new")).andExpect(status().isOk());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee CANNOT access /admin/dashboard")
        void adminDash_asEmp_403() throws Exception {
            mockMvc.perform(get("/admin/dashboard")).andExpect(status().isForbidden());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee CANNOT access /admin/inventory")
        void adminInv_asEmp_403() throws Exception {
            mockMvc.perform(get("/admin/inventory")).andExpect(status().isForbidden());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee CANNOT access /admin/requests")
        void adminReq_asEmp_403() throws Exception {
            mockMvc.perform(get("/admin/requests")).andExpect(status().isForbidden());
        }
    }

    @Nested @DisplayName("API Security")
    class ApiSecurityTests {

        @Test @WithAnonymousUser @DisplayName("/api/inventory → 401")
        void apiInv_noAuth_401() throws Exception {
            mockMvc.perform(get("/api/inventory")).andExpect(status().isUnauthorized());
        }

        @Test @WithAnonymousUser @DisplayName("/api/requests → 401")
        void apiReq_noAuth_401() throws Exception {
            mockMvc.perform(get("/api/requests")).andExpect(status().isUnauthorized());
        }

        @Test @WithMockUser(username = "john", authorities = {"ROLE_EMPLOYEE"})
        @DisplayName("Employee → /api/inventory → 403")
        void apiInv_asEmp_403() throws Exception {
            mockMvc.perform(get("/api/inventory")).andExpect(status().isForbidden());
        }

        @Test @WithMockUser(username = "admin", authorities = {"ROLE_ADMIN"})
        @DisplayName("Admin → /api/inventory → 200")
        void apiInv_asAdmin_200() throws Exception {
            mockMvc.perform(get("/api/inventory")).andExpect(status().isOk());
        }
    }
}
