package com.gocoffe.api.coffees.dto;

import com.gocoffe.api.coffees.model.Coffee;

import java.math.BigDecimal;
import java.util.UUID;

public record CoffeeResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String photoFilename
) {

    /**
     * Converte uma entidade {@link Coffee} em um DTO {@link CoffeeResponse}.
     */
    public static CoffeeResponse from(Coffee coffee) {
        return new CoffeeResponse(
                coffee.getId(),
                coffee.getName(),
                coffee.getDescription(),
                coffee.getPrice(),
                coffee.getPhotoFilename()
        );
    }
}
