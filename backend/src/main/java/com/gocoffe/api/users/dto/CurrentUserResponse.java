package com.gocoffe.api.users.dto;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;

public record CurrentUserResponse(
        String name,
        String email,
        Role role
        ) {

    public static CurrentUserResponse from(User user) {
        return new CurrentUserResponse(
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }
}
