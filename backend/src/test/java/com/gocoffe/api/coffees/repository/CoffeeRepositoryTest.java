package com.gocoffe.api.coffees.repository;

import com.gocoffe.api.TestcontainersConfiguration;
import com.gocoffe.api.coffees.model.Coffee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
public class CoffeeRepositoryTest {

    @Autowired
    private CoffeeRepository coffeeRepository;


    @Test
    void shouldReturnOnlyActiveCoffeesOrderedByName() {
        Coffee mocha = new Coffee("Mocha", "Forte", new BigDecimal("6.00"));
        Coffee americano = new Coffee("Americano", "Suave", new BigDecimal("7.00"));
        Coffee cappuccino = new Coffee("Cappuccino", "Cremoso", new BigDecimal("10.00"));


        americano.setActive(false);

        coffeeRepository.saveAll(List.of(mocha, americano, cappuccino));

        List<Coffee> activeCoffees = coffeeRepository.findByActiveTrueOrderByNameAsc();

        assertEquals(2, activeCoffees.size());
        assertEquals("Cappuccino", activeCoffees.get(0).getName());
        assertEquals("Mocha", activeCoffees.get(1).getName());
    }

    @Test
    void shouldReturnAllCoffeesOrderedByName() {
        Coffee mocha = new Coffee("Mocha", "Forte", new BigDecimal("6.00"));
        Coffee americano = new Coffee("Americano", "Suave", new BigDecimal("7.00"));

        americano.setActive(false);

        coffeeRepository.saveAll(List.of(mocha, americano));

        List<Coffee> coffees = coffeeRepository.findAllByOrderByNameAsc();

        assertEquals(2, coffees.size());
        assertEquals("Americano", coffees.get(0).getName());
        assertEquals("Mocha", coffees.get(1).getName());
    }
}
