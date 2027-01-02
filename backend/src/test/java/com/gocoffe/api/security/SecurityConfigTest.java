package com.gocoffe.api.security;

import com.gocoffe.api.coffees.controller.AdminCoffeeController;
import com.gocoffe.api.coffees.controller.CoffeeController;
import com.gocoffe.api.coffees.service.CoffeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({CoffeeController.class, AdminCoffeeController.class})
@Import({SecurityConfig.class, LoginAttemptService.class, CurrentUserDetailsConfiguration.class})
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoffeeService coffeeService;

    @Test
    void shouldAllowPublicRoutesWithoutLogin() throws Exception {
        mockMvc.perform(get("/api/coffees")).andExpect(status().isOk());
        // 404, e não 401: passou pela segurança, mas a foto não existe.
        mockMvc.perform(get("/api/photos/missing.jpg")).andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn401WithoutLogin() throws Exception {
        mockMvc.perform(get("/api/admin/coffees")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/staff/orders")).andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/coffees").with(csrf())).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void shouldAllowEmployeeOnlyInStaffRoutes() throws Exception {
        // A rota ainda não existe: 404 mostra que o acesso foi permitido.
        mockMvc.perform(get("/api/staff/orders")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/admin/coffees")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldAllowAdminInStaffAndAdminRoutes() throws Exception {
        mockMvc.perform(get("/api/staff/orders")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/admin/coffees")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldDenyUnknownRoutesEvenForAdmin() throws Exception {
        mockMvc.perform(get("/api/unknown")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void shouldRequireCsrfTokenToChangeData() throws Exception {
        mockMvc.perform(post("/api/admin/coffees")).andExpect(status().isForbidden());
    }
}
