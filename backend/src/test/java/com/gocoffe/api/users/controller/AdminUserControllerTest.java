package com.gocoffe.api.users.controller;

import com.gocoffe.api.common.ConflictException;
import com.gocoffe.api.security.CurrentUserDetailsConfiguration;
import com.gocoffe.api.security.LoginAttemptService;
import com.gocoffe.api.security.SecurityConfig;
import com.gocoffe.api.common.ResourceNotFoundException;
import com.gocoffe.api.users.dto.CreateUserRequest;
import com.gocoffe.api.users.dto.UpdateUserRequest;
import com.gocoffe.api.users.dto.UserResponse;
import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminUserController.class)
@Import({SecurityConfig.class, LoginAttemptService.class, CurrentUserDetailsConfiguration.class})
@WithMockUser(roles = "ADMIN")
class AdminUserControllerTest {

    private static final String VALID_BODY = """
            {"name": "Ana", "email": "ana@cafe.com", "password": "senha-de-teste", "role": "EMPLOYEE"}
            """;

    private static final String VALID_UPDATE = """
            {"name": "Ana", "email": "ana@cafe.com", "role": "EMPLOYEE", "active": true}
            """;

    private static final UserResponse ANA =
            new UserResponse(UUID.randomUUID(), "Ana", "ana@cafe.com", Role.EMPLOYEE, true);

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void shouldListTeamWithoutPassword() throws Exception {
        when(userService.findAll()).thenReturn(List.of(ANA));

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ANA.id().toString()))
                .andExpect(jsonPath("$[0].role").value("EMPLOYEE"))
                .andExpect(jsonPath("$[0].password").doesNotExist())
                .andExpect(jsonPath("$[0].passwordHash").doesNotExist());
    }

    @Test
    void shouldReturn201WhenUserIsValid() throws Exception {
        when(userService.create(new CreateUserRequest("Ana", "ana@cafe.com", "senha-de-teste", Role.EMPLOYEE)))
                .thenReturn(ANA);

        create(VALID_BODY)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(ANA.id().toString()))
                .andExpect(jsonPath("$.email").value("ana@cafe.com"));
    }

    @Test
    void shouldReturn400WithInvalidFields() throws Exception {
        create("""
                {"name": "A ", "email": "ana", "password": "curta"}
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists())
                .andExpect(jsonPath("$.errors.role").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturn400WhenRoleDoesNotExist() throws Exception {
        create(VALID_BODY.replace("EMPLOYEE", "CHEFE")).andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturn409WithReasonWhenThereIsConflict() throws Exception {
        when(userService.create(any())).thenThrow(new ConflictException("Motivo do conflito."));

        create(VALID_BODY)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Motivo do conflito."));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void shouldForbidEmployee() throws Exception {
        mockMvc.perform(get("/api/admin/users")).andExpect(status().isForbidden());
        create(VALID_BODY).andExpect(status().isForbidden());
        update(VALID_UPDATE).andExpect(status().isForbidden());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturn200WhenUpdateIsValid() throws Exception {
        when(userService.update(ANA.id(), new UpdateUserRequest("Ana", "ana@cafe.com", Role.EMPLOYEE, true)))
                .thenReturn(ANA);

        update(VALID_UPDATE)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ANA.id().toString()));
    }

    @Test
    void shouldReturn400WhenUpdateIsInvalid() throws Exception {
        update("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.active").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void shouldReturn404WhenUpdatedUserDoesNotExist() throws Exception {
        when(userService.update(any(), any())).thenThrow(new ResourceNotFoundException("Usuário não encontrado."));

        update(VALID_UPDATE).andExpect(status().isNotFound());
    }

    private ResultActions update(String body) throws Exception {
        return mockMvc.perform(put("/api/admin/users/{id}", ANA.id()).with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }

    private ResultActions create(String body) throws Exception {
        return mockMvc.perform(post("/api/admin/users").with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body));
    }
}
