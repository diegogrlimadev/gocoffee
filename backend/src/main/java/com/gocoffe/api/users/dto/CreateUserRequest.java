package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import jakarta.validation.constraints.*;
import java.nio.charset.StandardCharsets;

public record CreateUserRequest(

        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 100,
                message = "O nome deve ter entre 2 e 100 caracteres.")
        String name,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        @NotBlank(message = "A senha é obrigatória.")
        @Size(min = 12,
                message = "A senha deve ter pelo menos 12 caracteres.")
        String password,

        @NotNull(message = "O perfil é obrigatório.")
        Role role

) {

    public CreateUserRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip();
    }

    @AssertTrue(message = "A senha é longa demais.")
    public boolean isPasswordWithinLimit() {
        return password == null
                || password.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}