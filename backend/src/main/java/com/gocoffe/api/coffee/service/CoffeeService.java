package com.gocoffe.api.coffee.service;

import com.gocoffe.api.coffee.dto.CoffeeResponse;
import com.gocoffe.api.coffee.repository.CoffeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CoffeeService {
    private final CoffeeRepository coffeeRepository;

    public CoffeeService(CoffeeRepository coffeeRepository) {
        this.coffeeRepository = coffeeRepository;
    }

    public List<CoffeeResponse> findMenu() {

        List<CoffeeResponse> coffeeActives = coffeeRepository.findByActiveTrueOrderByNameAsc()
                .stream().map(CoffeeResponse::from).toList();

        return coffeeActives;
    }
}
