package com.gocoffe.api.users.controller;

import com.gocoffe.api.users.dto.CurrentUserResponse;
import com.gocoffe.api.users.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/me")
public class CurrentUserController {

    private final UserService userService;

    public CurrentUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public CurrentUserResponse find(Principal principal) {
        return userService.findCurrent(principal.getName());
    }
}
