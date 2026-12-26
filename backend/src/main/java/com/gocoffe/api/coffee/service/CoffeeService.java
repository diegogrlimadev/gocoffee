package com.gocoffe.api.coffee.service;

import com.gocoffe.api.coffee.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffee.dto.CoffeeResponse;
import com.gocoffe.api.coffee.dto.CreateCoffeeRequest;
import com.gocoffe.api.coffee.model.Coffee;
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

    public AdminCoffeeResponse create(CreateCoffeeRequest request) {

        Coffee entity = new Coffee(
                request.name(),
                request.description(),
                request.price()
        );

        var savedEntity = this.coffeeRepository.save(entity);

        return AdminCoffeeResponse.from(savedEntity);
    }

    public List<AdminCoffeeResponse> findAll() {
        List<AdminCoffeeResponse> coffees = coffeeRepository.findAllByOrderByNameAsc()
                .stream().map(AdminCoffeeResponse::from).toList();

        return coffees;
    }
}
