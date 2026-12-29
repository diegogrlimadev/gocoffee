package com.gocoffe.api.coffees.controller;

import com.gocoffe.api.coffees.dto.CoffeeResponse;
import com.gocoffe.api.coffees.service.CoffeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/coffees")
public class CoffeeController {

    private final CoffeeService coffeeService;

    public CoffeeController(CoffeeService coffeeService) {
        this.coffeeService = coffeeService;
    }

    @GetMapping
    public List<CoffeeResponse> findMenu() {
        return coffeeService.findMenu();
    }


}
