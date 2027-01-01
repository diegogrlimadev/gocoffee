package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @NotBlank(message = "O nome é obrigatório.")
        @Size(min = 2, max = 100,
                message = "O nome deve ter entre 2 e 100 caracteres.")
        String name,

        @NotBlank(message = "O e-mail é obrigatório.")
        @Email(message = "E-mail inválido.")
        @Size(max = 254, message = "O e-mail deve ter no máximo 254 caracteres.")
        String email,

        @NotNull(message = "O perfil é obrigatório.")
        Role role,

        @NotNull(message = "Informe se a pessoa está ativa")
        Boolean active
) {
    public UpdateUserRequest {
        name = name == null ? null : name.strip();
        email = email == null ? null : email.strip();
    }
}
