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
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@Transactional
class LoginTest {

    private static final String PASSWORD = "senha-de-teste";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        String hash = passwordEncoder.encode(PASSWORD);
        User inactive = new User("Caio", "caio@cafe.com", hash, Role.ADMIN);
        inactive.setActive(false);

        userRepository.save(new User("Ana", "ana@cafe.com", hash, Role.ADMIN));
        userRepository.save(new User("Bia", "bia@cafe.com", hash, Role.EMPLOYEE));
        userRepository.saveAndFlush(inactive);
    }

    @Test
    void shouldKeepAdminLoggedInAfterLogin() throws Exception {
        MockHttpSession session = sessionAfterLogin("  Ana@Cafe.com ");

        mockMvc.perform(get("/api/admin/coffees").session(session)).andExpect(status().isOk());
    }

    @Test
    void shouldForbidAdminRoutesToLoggedInEmployee() throws Exception {
        MockHttpSession session = sessionAfterLogin("bia@cafe.com");

        mockMvc.perform(get("/api/admin/coffees").session(session)).andExpect(status().isForbidden());
    }

    @Test
    void shouldTellWhoIsLoggedIn() throws Exception {
        mockMvc.perform(get("/api/me").session(sessionAfterLogin("  Ana@Cafe.com ")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"name": "Ana", "email": "ana@cafe.com", "role": "ADMIN"}
                        """, JsonCompareMode.STRICT));

        mockMvc.perform(get("/api/me").session(sessionAfterLogin("bia@cafe.com")))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"name": "Bia", "email": "bia@cafe.com", "role": "EMPLOYEE"}
                        """, JsonCompareMode.STRICT));
    }

    @Test
    void shouldReturn401WhenNobodyIsLoggedIn() throws Exception {
        mockMvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnSameResponseForEveryLoginFailure() throws Exception {
        assertLoginFails("ana@cafe.com", "senha-errada");
        assertLoginFails("ninguem@cafe.com", PASSWORD);
        assertLoginFails("caio@cafe.com", PASSWORD);
    }

    @Test
    void shouldEndSessionAfterLogout() throws Exception {
        MockHttpSession session = sessionAfterLogin("ana@cafe.com");

        mockMvc.perform(postWithCsrf("/api/logout").session(session)).andExpect(status().isNoContent());

        mockMvc.perform(get("/api/admin/coffees")).andExpect(status().isUnauthorized());
        assertTrue(session.isInvalid());
    }

    @Test
    void shouldRequireCsrfTokenToLogin() throws Exception {
        mockMvc.perform(post("/api/login").param("email", "ana@cafe.com").param("password", PASSWORD))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturn429AfterFiveFailuresEvenWithCorrectPassword() throws Exception {
        String attacker = "192.0.2.10";

        for (int i = 0; i < 5; i++) {
            loginFrom(attacker, "ana@cafe.com", "senha-errada").andExpect(status().isUnauthorized());
        }

        loginFrom(attacker, "ana@cafe.com", PASSWORD).andExpect(status().isTooManyRequests());
        // Quem está em outro endereço continua entrando.
        loginFrom("192.0.2.11", "ana@cafe.com", PASSWORD).andExpect(status().isNoContent());
    }

    @Test
    void shouldBlockUnknownEmailInTheSameWay() throws Exception {
        for (int i = 0; i < 5; i++) {
            loginFrom("192.0.2.12", "ninguem@cafe.com", PASSWORD).andExpect(status().isUnauthorized());
        }

        loginFrom("192.0.2.12", "ninguem@cafe.com", PASSWORD).andExpect(status().isTooManyRequests());
    }

    @Test
    void shouldResetFailuresAfterSuccessfulLogin() throws Exception {
        String address = "192.0.2.13";

        for (int round = 0; round < 2; round++) {
            for (int i = 0; i < 4; i++) {
                loginFrom(address, "ana@cafe.com", "senha-errada").andExpect(status().isUnauthorized());
            }
            loginFrom(address, "  Ana@Cafe.com ", PASSWORD).andExpect(status().isNoContent());
        }
    }

    @Test
    void shouldReturn401WhenEmailIsMissing() throws Exception {
        mockMvc.perform(postWithCsrf("/api/login").param("password", PASSWORD))
                .andExpect(status().isUnauthorized());
    }

    private MockHttpSession sessionAfterLogin(String email) throws Exception {
        return (MockHttpSession) login(email, PASSWORD)
                .andExpect(status().isNoContent())
                .andReturn().getRequest().getSession(false);
    }

    private void assertLoginFails(String email, String password) throws Exception {
        login(email, password)
                .andExpect(status().isUnauthorized())
                .andExpect(content().string(""));
    }

    private ResultActions loginFrom(String address, String email, String password) throws Exception {
        return mockMvc.perform(postWithCsrf("/api/login")
                .param("email", email)
                .param("password", password)
                .with(request -> {
                    request.setRemoteAddr(address);
                    return request;
                }));
    }

    private ResultActions login(String email, String password) throws Exception {
        return mockMvc.perform(postWithCsrf("/api/login")
                .param("email", email)
                .param("password", password));
    }

    // Faz como o Angular: lê o cookie XSRF-TOKEN e devolve o valor no cabeçalho X-XSRF-TOKEN.
    // Não usa o csrf() do Spring porque ele troca o cookie por uma versão só de testes.
    private MockHttpServletRequestBuilder postWithCsrf(String url) throws Exception {
        Cookie token = mockMvc.perform(get("/api/coffees")).andReturn().getResponse().getCookie("XSRF-TOKEN");
        assertNotNull(token);

        return post(url).cookie(token).header("X-XSRF-TOKEN", token.getValue());
    }
}
