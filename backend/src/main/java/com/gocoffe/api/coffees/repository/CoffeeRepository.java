package com.gocoffe.api.coffees.repository;

import com.gocoffe.api.coffees.model.Coffee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CoffeeRepository extends JpaRepository<Coffee, UUID> {

    List<Coffee> findByActiveTrueOrderByNameAsc();

    List<Coffee> findAllByOrderByNameAsc();
}
