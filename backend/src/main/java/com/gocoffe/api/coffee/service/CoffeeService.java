package com.gocoffe.api.coffee.service;

import com.gocoffe.api.coffee.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffee.dto.CoffeeRequest;
import com.gocoffe.api.coffee.dto.CoffeeResponse;
import com.gocoffe.api.coffee.model.Coffee;
import com.gocoffe.api.coffee.repository.CoffeeRepository;
import com.gocoffe.api.common.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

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

    public AdminCoffeeResponse create(CoffeeRequest request) {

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

    public AdminCoffeeResponse update(UUID id, CoffeeRequest request) {
        Coffee coffee = findCoffee(id);

        coffee.setName(request.name());
        coffee.setDescription(request.description());
        coffee.setPrice(request.price());

        var updatedCoffee = this.coffeeRepository.save(coffee);

        return AdminCoffeeResponse.from(updatedCoffee);

    }

    public AdminCoffeeResponse updateActive(UUID id, boolean active) {
        var coffee = findCoffee(id);

        coffee.setActive(active);

        var updatedCoffee = this.coffeeRepository.save(coffee);

        return AdminCoffeeResponse.from(updatedCoffee);
    }

    private Coffee findCoffee(UUID id) {
        return coffeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Café não encontrado."));
    }

}
