package com.gocoffe.api.coffees.controller;

import com.gocoffe.api.coffees.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffees.dto.CoffeeActiveRequest;
import com.gocoffe.api.coffees.dto.CoffeeRequest;
import com.gocoffe.api.coffees.service.CoffeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/coffees")
public class AdminCoffeeController {

    private final CoffeeService coffeeService;

    public AdminCoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AdminCoffeeResponse create(@Valid @RequestBody CoffeeRequest request) {
        return coffeeService.create(request);
    }

    @GetMapping
    public List<AdminCoffeeResponse> findAll() {
        return coffeeService.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public AdminCoffeeResponse update(@PathVariable UUID id, @Valid @RequestBody CoffeeRequest request) {
        return coffeeService.update(id, request);
    }

    @PatchMapping("/{id}/active")
    public AdminCoffeeResponse updateActive(@PathVariable UUID id, @Valid @RequestBody CoffeeActiveRequest request) {
        return coffeeService.updateActive(id, request.active());
    }

    @PutMapping("/{id}/photo")
    public AdminCoffeeResponse updatePhoto(
            @PathVariable UUID id,
            @RequestParam("photo") MultipartFile photo) throws IOException {
        return this.coffeeService.updatePhoto(id, photo.getBytes());
    }
}
