package com.gocoffe.api.coffees.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;


public class CoffeeTest {

    private static final BigDecimal PRICE = new BigDecimal("6.00");

    @Test
    void shouldTrimName() {
        Coffee coffee = new Coffee(
                "  Espresso  ",
                null,
                PRICE
        );

        assertEquals("Espresso", coffee.getName());
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        String blankName = "   ";

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Coffee(blankName, null, PRICE));

        assertEquals("O nome não pode ser nulo ou vazio", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenNameHasMoreThan100Characters() {
        String nameTooLong = "a".repeat(101);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Coffee(nameTooLong, null, PRICE));

        assertEquals("O nome deve ter no máximo 100 caracteres.", exception.getMessage());
    }

    @Test
    void shouldAllowNameWith100Characters() {
        String maxLengthName = "a".repeat(100);

        assertDoesNotThrow(() -> new Coffee(maxLengthName, null, PRICE));
    }

    @Test
    void shouldReturnNullWhenDescriptionIsBlank() {
        Coffee coffee = new Coffee(
                "Espresso",
                "  ",
                PRICE
        );

        assertNull(coffee.getDescription());
    }

    @Test
    void shouldThrowExceptionWhenDescriptionHasMoreThan500Characters() {
        String descriptionTooLong = "a".repeat(501);

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Coffee("Espresso", descriptionTooLong, PRICE));

        assertEquals("A descrição deve ter no máximo 500 caracteres.", exception.getMessage());
    }

    @Test
    void shouldRejectNegativePrice() {
        BigDecimal negativePrice = new BigDecimal("-5");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Coffee("Espresso", null, negativePrice));

        assertEquals("O preço deve ser maior que zero", exception.getMessage());
    }

    @Test
    void shouldThrowExceptionWhenPriceIsZero() {
        BigDecimal priceZero = BigDecimal.ZERO;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> new Coffee("Espresso", null, priceZero));

        assertEquals("O preço deve ser maior que zero", exception.getMessage());
    }

    @Test
    void shouldRejectPriceWithMoreThanTwoDecimalPlaces() {
        BigDecimal priceInvalid = new BigDecimal("6.999");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new Coffee("Espresso", null, priceInvalid);
        });

        assertEquals("O preço deve ter no máximo 2 casas decimais.", exception.getMessage());
    }

    @Test
    void shouldCreateCoffeeWithActiveStatus() {
        Coffee coffee = new Coffee(
                "Espresso",
                "  ",
                PRICE
        );

        assertTrue(coffee.isActive());
    }

    @Test
    void shouldThrowExceptionWhenSettingNegativePrice() {
        Coffee coffee = new Coffee(
                "Espresso",
                "  ",
                PRICE
        );

        BigDecimal priceNegative = new BigDecimal("-5.00");

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            coffee.setPrice(priceNegative);
        });

        assertEquals("O preço deve ser maior que zero", exception.getMessage());
    }

    @Test
    void shouldCreateCoffeeWithValidPrice(){
        BigDecimal price = new BigDecimal("6");

        Coffee coffee = new Coffee(
                "Espresso",
                null,
                price
        );

        assertEquals(0, new BigDecimal("6.00").compareTo(coffee.getPrice()));
    }
}
