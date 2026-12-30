package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;

import java.util.UUID;

public record UserResponse(
        UUID id,
        String name,
        String email,
        Role role,
        boolean active
) {


    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole(),
                user.isActive()
        );
    }
}
