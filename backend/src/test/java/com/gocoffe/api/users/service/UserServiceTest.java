package com.gocoffe.api.users.service;

import com.gocoffe.api.TestcontainersConfiguration;
import com.gocoffe.api.common.ConflictException;
import com.gocoffe.api.common.ResourceNotFoundException;
import com.gocoffe.api.users.dto.CreateUserRequest;
import com.gocoffe.api.users.dto.UpdateUserRequest;
import com.gocoffe.api.users.dto.UserResponse;
import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Sem @Transactional: cada cadastro precisa ser gravado de verdade, como na API.
@SpringBootTest
@Import(TestcontainersConfiguration.class)
class UserServiceTest {

    private static final String PASSWORD = "senha-de-teste";
    private static final String DUPLICATED_EMAIL = "Já existe um usuário cadastrado com este e-mail.";

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void cleanUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldCreateActiveUserWithPasswordHash() {
        UserResponse response = userService.create(request("Ana", "Ana@Cafe.com"));

        User saved = userRepository.findByEmail("ana@cafe.com").orElseThrow();

        assertNotNull(response.id());
        assertEquals(new UserResponse(saved.getId(), "Ana", "ana@cafe.com", Role.EMPLOYEE, true), response);
        assertTrue(saved.getPasswordHash().startsWith("{bcrypt}"));
        assertTrue(passwordEncoder.matches(PASSWORD, saved.getPasswordHash()));
    }

    @Test
    void shouldListTeamByName() {
        userService.create(request("Caio", "caio@cafe.com"));
        userService.create(request("Ana", "ana@cafe.com"));
        userService.create(request("Bia", "bia@cafe.com"));

        assertEquals(List.of("Ana", "Bia", "Caio"),
                userService.findAll().stream().map(UserResponse::name).toList());
    }

    @Test
    void shouldRejectDuplicatedEmail() {
        userService.create(request("Ana", "ana@cafe.com"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> userService.create(request("Outra Ana", "ana@cafe.com")));

        assertEquals(DUPLICATED_EMAIL, exception.getMessage());
        assertEquals(1, userRepository.count());
    }

    @Test
    void shouldExplainDuplicatedEmailEvenWithDifferentCase() {
        userService.create(request("Ana", "ana@cafe.com"));

        ConflictException exception = assertThrows(ConflictException.class,
                () -> userService.create(request("Outra Ana", "ANA@cafe.com")));

        assertEquals(DUPLICATED_EMAIL, exception.getMessage());
    }

    @Test
    void shouldCreateOnlyOneUserWhenRequestsAreSimultaneous() throws Exception {
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Boolean>> results = new ArrayList<>();

        try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
            for (int i = 0; i < 5; i++) {
                results.add(executor.submit(() -> {
                    start.await();
                    try {
                        userService.create(request("Ana", "ana@cafe.com"));
                        return true;
                    } catch (ConflictException exception) {
                        return false;
                    }
                }));
            }
            start.countDown();
        }

        int created = 0;
        for (Future<Boolean> result : results) {
            // Qualquer erro que não seja ConflictException faz o get() falhar.
            if (result.get()) {
                created++;
            }
        }

        assertEquals(1, created);
        assertEquals(1, userRepository.count());
    }

    @Test
    void shouldUpdateUserAndKeepPassword() {
        saveUser("Ana", Role.ADMIN);
        User bia = saveUser("Bia", Role.EMPLOYEE);

        UserResponse response = userService.update(bia.getId(),
                new UpdateUserRequest("Beatriz", "Beatriz@Cafe.com", Role.ADMIN, false));

        assertEquals(new UserResponse(bia.getId(), "Beatriz", "beatriz@cafe.com", Role.ADMIN, false), response);
        assertEquals(bia.getPasswordHash(), find(bia).getPasswordHash());
    }

    @Test
    void shouldReactivateUser() {
        saveUser("Ana", Role.ADMIN);
        User bia = saveUser("Bia", Role.EMPLOYEE);

        userService.update(bia.getId(), update(bia, Role.EMPLOYEE, false));
        userService.update(bia.getId(), update(bia, Role.EMPLOYEE, true));

        assertTrue(find(bia).isActive());
    }

    @Test
    void shouldKeepLastActiveAdmin() {
        User ana = saveUser("Ana", Role.ADMIN);
        User caio = saveUser("Caio", Role.ADMIN);
        // O Caio continua administrador, mas inativo: não conta.
        userService.update(caio.getId(), update(caio, Role.ADMIN, false));

        assertThrows(ConflictException.class,
                () -> userService.update(ana.getId(), update(ana, Role.ADMIN, false)));
        assertThrows(ConflictException.class,
                () -> userService.update(ana.getId(), update(ana, Role.EMPLOYEE, true)));

        assertEquals(Role.ADMIN, find(ana).getRole());
        assertTrue(find(ana).isActive());
    }

    @Test
    void shouldAllowLastAdminToChangeOwnName() {
        User ana = saveUser("Ana", Role.ADMIN);

        assertDoesNotThrow(() -> userService.update(ana.getId(),
                new UpdateUserRequest("Ana Maria", ana.getEmail(), Role.ADMIN, true)));
        assertEquals("Ana Maria", find(ana).getName());
    }

    @Test
    void shouldRejectEmailOfAnotherUserOnUpdate() {
        saveUser("Ana", Role.ADMIN);
        User bia = saveUser("Bia", Role.EMPLOYEE);

        assertThrows(ConflictException.class, () -> userService.update(bia.getId(),
                new UpdateUserRequest("Bia", "ANA@cafe.com", Role.EMPLOYEE, true)));
        assertEquals("bia@cafe.com", find(bia).getEmail());
    }

    @Test
    void shouldFailWhenUpdatedUserDoesNotExist() {
        assertThrows(ResourceNotFoundException.class, () -> userService.update(UUID.randomUUID(),
                new UpdateUserRequest("Ana", "ana@cafe.com", Role.ADMIN, true)));
    }

    @Test
    void shouldKeepOneAdminWhenTwoAreDeactivatedAtTheSameTime() throws Exception {
        // Repete porque o erro de concorrência só aparece às vezes.
        for (int round = 0; round < 30; round++) {
            userRepository.deleteAll();
            List<User> admins = List.of(saveUser("Ana", Role.ADMIN), saveUser("Bia", Role.ADMIN));
            CountDownLatch start = new CountDownLatch(1);
            List<Future<?>> results = new ArrayList<>();

            try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
                for (User admin : admins) {
                    results.add(executor.submit(() -> {
                        start.await();
                        try {
                            userService.update(admin.getId(), update(admin, Role.ADMIN, false));
                        } catch (ConflictException exception) {
                            // Esperado para quem chegou por último.
                        }
                        return null;
                    }));
                }
                start.countDown();
            }

            for (Future<?> result : results) {
                result.get();
            }
            assertEquals(1, userRepository.findAll().stream().filter(User::isActive).count(),
                    "Administradores ativos na rodada " + round);
        }
    }

    private User saveUser(String name, Role role) {
        return userRepository.saveAndFlush(
                new User(name, name + "@cafe.com", "hash-de-teste", role));
    }

    private User find(User user) {
        return userRepository.findById(user.getId()).orElseThrow();
    }

    private static UpdateUserRequest update(User user, Role role, boolean active) {
        return new UpdateUserRequest(user.getName(), user.getEmail(), role, active);
    }

    private static CreateUserRequest request(String name, String email) {
        return new CreateUserRequest(name, email, PASSWORD, Role.EMPLOYEE);
    }
}
