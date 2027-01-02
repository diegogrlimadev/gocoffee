package com.gocoffe.api.security;

import com.gocoffe.api.TestcontainersConfiguration;
import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class ActiveUserTest {

    private static final String PASSWORD = "senha-de-teste";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private User ana;
    private MockHttpSession session;

    @BeforeEach
    void logIn() throws Exception {
        ana = userRepository.saveAndFlush(
                new User("Ana", "ana@cafe.com", passwordEncoder.encode(PASSWORD), Role.ADMIN));

        Cookie csrf = mockMvc.perform(get("/api/coffees")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(csrf);

        session = (MockHttpSession) mockMvc.perform(post("/api/login")
                        .cookie(csrf)
                        .header("X-XSRF-TOKEN", csrf.getValue())
                        .param("email", "ana@cafe.com")
                        .param("password", PASSWORD))
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
        assertNotNull(session);
    }

    @Test
    void shouldKeepSessionOfActiveUser() throws Exception {
        ana.setName("Ana Maria");
        userRepository.saveAndFlush(ana);

        open("/api/admin/coffees").andExpect(status().isOk());
        open("/api/admin/coffees").andExpect(status().isOk());
        assertFalse(session.isInvalid());
    }

    @Test
    void shouldEndSessionWhenUserIsDeactivated() throws Exception {
        ana.setActive(false);
        userRepository.saveAndFlush(ana);

        open("/api/admin/coffees").andExpect(status().isUnauthorized());
        assertTrue(session.isInvalid());
    }

    @Test
    void shouldEndSessionWhenRoleChanges() throws Exception {
        ana.setRole(Role.EMPLOYEE);
        userRepository.saveAndFlush(ana);

        open("/api/admin/coffees").andExpect(status().isUnauthorized());
        assertTrue(session.isInvalid());
    }

    @Test
    void shouldEndSessionWhenEmailChanges() throws Exception {
        ana.setEmail("ana.maria@cafe.com");
        userRepository.saveAndFlush(ana);

        open("/api/admin/coffees").andExpect(status().isUnauthorized());
        assertTrue(session.isInvalid());
    }

    @Test
    void shouldStillShowMenuToDeactivatedUser() throws Exception {
        ana.setActive(false);
        userRepository.saveAndFlush(ana);

        open("/api/coffees").andExpect(status().isOk());
        assertTrue(session.isInvalid());
    }

    private ResultActions open(String path) throws Exception {
        return mockMvc.perform(get(path).session(session));
    }
}
