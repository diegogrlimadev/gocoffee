package com.gocoffe.api.coffee.controller;

import com.gocoffe.api.coffee.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffee.dto.CreateCoffeeRequest;
import com.gocoffe.api.coffee.service.CoffeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/coffees")
public class AdminCoffeeController {

    private final CoffeeService coffeeService;

    public AdminCoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminCoffeeResponse create(@Valid @RequestBody CreateCoffeeRequest request) {
        return coffeeService.create(request);
    }

    @GetMapping
    public List<AdminCoffeeResponse> findAll() {
        return coffeeService.findAll();
    }
}
