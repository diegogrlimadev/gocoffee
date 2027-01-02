package com.gocoffe.api.users.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserTest {

    private static final String HASH = "hash-de-teste";

    @Test
    void shouldCreateActiveUser() {
        User user = new User("Ana", "ana@cafe.com", HASH, Role.ADMIN);

        assertEquals("Ana", user.getName());
        assertEquals("ana@cafe.com", user.getEmail());
        assertEquals(HASH, user.getPasswordHash());
        assertEquals(Role.ADMIN, user.getRole());
        assertTrue(user.isActive());
    }

    @Test
    void shouldNormalizeEmail() {
        User user = validUser();
        assertEquals("ana@cafe.com", new User("Ana", "  Ana@Cafe.COM ", HASH, Role.ADMIN).getEmail());

        user.setEmail(" BIA@cafe.com ");
        assertEquals("bia@cafe.com", user.getEmail());
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertInvalid("O e-mail não pode ser nulo ou vazio.", () -> new User("Ana", null, HASH, Role.ADMIN));
        assertInvalid("O e-mail não pode ser nulo ou vazio.", () -> validUser().setEmail("  "));
        assertInvalid("O e-mail deve ter no máximo 254 caracteres.", () -> validUser().setEmail("a".repeat(255)));
    }

    @Test
    void shouldAcceptNameAtLimitsAndStripSpaces() {
        User user = validUser();

        user.setName("  Jô ");
        assertEquals("Jô", user.getName());

        user.setName("a".repeat(100));
        assertEquals(100, user.getName().length());
    }

    @Test
    void shouldRejectInvalidName() {
        assertInvalid("O nome não pode ser nulo ou vazio.", () -> new User(null, "ana@cafe.com", HASH, Role.ADMIN));
        assertInvalid("O nome não pode ser nulo ou vazio.", () -> validUser().setName("  "));
        assertInvalid("O nome deve ter de 2 a 100 caracteres.", () -> validUser().setName("A  "));
        assertInvalid("O nome deve ter de 2 a 100 caracteres.", () -> validUser().setName("a".repeat(101)));
    }

    @Test
    void shouldRejectMissingPasswordHash() {
        String message = "O hash da senha não pode ser nulo ou vazio.";

        assertInvalid(message, () -> new User("Ana", "ana@cafe.com", null, Role.ADMIN));
        assertInvalid(message, () -> validUser().setPasswordHash(" "));
    }

    @Test
    void shouldRejectMissingRole() {
        assertInvalid("O perfil não pode ser nulo.", () -> new User("Ana", "ana@cafe.com", HASH, null));
        assertInvalid("O perfil não pode ser nulo.", () -> validUser().setRole(null));
    }

    private static User validUser() {
        return new User("Ana", "ana@cafe.com", HASH, Role.EMPLOYEE);
    }

    private static void assertInvalid(String message, Executable action) {
        assertEquals(message, assertThrows(IllegalArgumentException.class, action).getMessage());
    }
}
