package com.gocoffe.api.coffees.dto;

import jakarta.validation.constraints.NotNull;

public record CoffeeActiveRequest(
        @NotNull(message = "Informe se o café está ativo.")
        Boolean active
) {
}
