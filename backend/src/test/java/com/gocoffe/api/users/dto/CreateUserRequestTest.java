package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateUserRequestTest {

    private static final String PASSWORD = "senha-de-teste";

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void createValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    @Test
    void shouldAcceptValidRequestAndStripSpaces() {
        var request = new CreateUserRequest(" Ana ", " ana@cafe.com ", PASSWORD, Role.EMPLOYEE);

        assertEquals(Set.of(), invalidFields(request));
        assertEquals("Ana", request.name());
        assertEquals("ana@cafe.com", request.email());
    }

    @Test
    void shouldKeepSpacesInPassword() {
        var request = new CreateUserRequest("Ana", "ana@cafe.com", " senha com espaco ", Role.EMPLOYEE);

        assertEquals(" senha com espaco ", request.password());
    }

    @Test
    void shouldRequireEveryField() {
        var request = new CreateUserRequest(null, null, null, null);

        assertEquals(Set.of("name", "email", "password", "role"), invalidFields(request));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "A "})
    void shouldRejectShortName(String name) {
        assertEquals(Set.of("name"),
                invalidFields(new CreateUserRequest(name, "ana@cafe.com", PASSWORD, Role.ADMIN)));
    }

    @Test
    void shouldRejectNameLongerThan100Characters() {
        assertEquals(Set.of(),
                invalidFields(new CreateUserRequest("a".repeat(100), "ana@cafe.com", PASSWORD, Role.ADMIN)));
        assertEquals(Set.of("name"),
                invalidFields(new CreateUserRequest("a".repeat(101), "ana@cafe.com", PASSWORD, Role.ADMIN)));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ana", "ana@", "@cafe.com", "ana maria@cafe.com"})
    void shouldRejectInvalidEmail(String email) {
        assertEquals(Set.of("email"),
                invalidFields(new CreateUserRequest("Ana", email, PASSWORD, Role.ADMIN)));
    }

    @Test
    void shouldRejectPasswordShorterThan12Characters() {
        assertEquals(Set.of("password"), invalidFields(withPassword("a".repeat(11))));
        assertEquals(Set.of(), invalidFields(withPassword("a".repeat(12))));
    }

    @Test
    void shouldLimitPasswordTo72Bytes() {
        assertEquals(Set.of(), invalidFields(withPassword("a".repeat(72))));
        assertEquals(Set.of("passwordWithinLimit"), invalidFields(withPassword("a".repeat(73))));
        // "é" ocupa 2 bytes: 37 letras somam 74.
        assertEquals(Set.of("passwordWithinLimit"), invalidFields(withPassword("é".repeat(37))));
    }

    private static CreateUserRequest withPassword(String password) {
        return new CreateUserRequest("Ana", "ana@cafe.com", password, Role.ADMIN);
    }

    private static Set<String> invalidFields(CreateUserRequest request) {
        return validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());
    }
}
