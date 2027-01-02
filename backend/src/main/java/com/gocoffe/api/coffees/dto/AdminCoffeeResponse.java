package com.gocoffe.api.coffees.dto;

import com.gocoffe.api.coffees.model.Coffee;

import java.math.BigDecimal;
import java.util.UUID;

public record AdminCoffeeResponse(
        UUID id,
        String name,
        String description,
        BigDecimal price,
        String photoFilename,
        boolean active
) {
    public static AdminCoffeeResponse from(Coffee coffee) {
        return new AdminCoffeeResponse(
                coffee.getId(),
                coffee.getName(),
                coffee.getDescription(),
                coffee.getPrice(),
                coffee.getPhotoFilename(),
                coffee.isActive()
        );
    }
}
