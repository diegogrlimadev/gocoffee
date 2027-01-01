package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateUserRequestTest {

    @Test
    void shouldAcceptValidRequestAndStripSpaces() {
        var request = new UpdateUserRequest(" Ana ", " ana@cafe.com ", Role.ADMIN, false);

        assertEquals(Set.of(), invalidFields(request));
        assertEquals("Ana", request.name());
        assertEquals("ana@cafe.com", request.email());
    }

    @Test
    void shouldRequireEveryField() {
        assertEquals(Set.of("name", "email", "role", "active"),
                invalidFields(new UpdateUserRequest(null, null, null, null)));
    }

    @Test
    void shouldRejectInvalidNameAndEmail() {
        assertEquals(Set.of("name", "email"),
                invalidFields(new UpdateUserRequest("A ", "ana", Role.ADMIN, true)));
    }

    private static Set<String> invalidFields(UpdateUserRequest request) {
        try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
            return factory.getValidator().validate(request).stream()
                    .map(violation -> violation.getPropertyPath().toString())
                    .collect(Collectors.toSet());
        }
    }
}
