package com.gocoffe.api.coffees.service;

import com.gocoffe.api.coffees.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffees.dto.CoffeeRequest;
import com.gocoffe.api.coffees.model.Coffee;
import com.gocoffe.api.coffees.repository.CoffeeRepository;
import com.gocoffe.api.common.InvalidPhotoException;
import com.gocoffe.api.common.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CoffeeServiceTest {

    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1};

    @Mock
    private CoffeeRepository coffeeRepository;

    @Mock
    private PhotoStorage photoStorage;

    @InjectMocks
    private CoffeeService coffeeService;

    @Test
    void shouldUpdateCoffeeFields() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));
        CoffeeRequest request = new CoffeeRequest(
                "Latte Grande",
                "Mais cremoso",
                new BigDecimal("14.00")
        );

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(coffeeRepository.save(coffee)).thenReturn(coffee);

        AdminCoffeeResponse response = coffeeService.update(id, request);

        assertEquals("Latte Grande", response.name());
        assertEquals("Mais cremoso", response.description());
        assertEquals(new BigDecimal("14.00"), response.price());
    }

    @Test
    void shouldThrowExceptionWhenCoffeeDoesNotExist() {
        UUID id = UUID.randomUUID();
        CoffeeRequest request = new CoffeeRequest("Latte Grande", null, new BigDecimal("14.00"));

        when(coffeeRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> coffeeService.update(id, request));

        verify(coffeeRepository, never()).save(any());
    }

    @Test
    void shouldKeepCoffeeInactiveWhenDeactivatedTwice() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(coffeeRepository.save(coffee)).thenReturn(coffee);

        assertFalse(coffeeService.updateActive(id, false).active());
        assertFalse(coffeeService.updateActive(id, false).active());
    }

    @Test
    void shouldReactivateCoffee() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));
        coffee.setActive(false);

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(coffeeRepository.save(coffee)).thenReturn(coffee);

        assertTrue(coffeeService.updateActive(id, true).active());

        verify(coffeeRepository).save(coffee);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingActiveOfMissingCoffee() {
        UUID id = UUID.randomUUID();

        when(coffeeRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> coffeeService.updateActive(id, false));

        verify(coffeeRepository, never()).save(any());
    }

    @Test
    void shouldSavePhotoAndStoreFilename() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(photoStorage.save(JPEG, "jpg")).thenReturn("new-photo.jpg");
        when(coffeeRepository.save(coffee)).thenReturn(coffee);

        AdminCoffeeResponse response = coffeeService.updatePhoto(id, JPEG);

        assertEquals("new-photo.jpg", response.photoFilename());
        verify(coffeeRepository).save(coffee);
    }

    @Test
    void shouldNotSavePhotoWhenContentIsInvalid() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));

        assertThrows(InvalidPhotoException.class, () -> coffeeService.updatePhoto(id, new byte[]{1, 2, 3}));

        verify(photoStorage, never()).save(any(), any());
        verify(coffeeRepository, never()).save(any());
    }

    @Test
    void shouldNotSavePhotoWhenCoffeeDoesNotExist() {
        UUID id = UUID.randomUUID();

        when(coffeeRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> coffeeService.updatePhoto(id, JPEG));

        verify(photoStorage, never()).save(any(), any());
    }

    @Test
    void shouldDeleteOldPhotoOnlyAfterSavingCoffee() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));
        coffee.setPhotoFilename("old-photo.jpg");

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(photoStorage.save(JPEG, "jpg")).thenReturn("new-photo.jpg");
        when(coffeeRepository.save(coffee)).thenReturn(coffee);

        coffeeService.updatePhoto(id, JPEG);

        InOrder order = inOrder(photoStorage, coffeeRepository);
        order.verify(photoStorage).save(JPEG, "jpg");
        order.verify(coffeeRepository).save(coffee);
        order.verify(photoStorage).delete("old-photo.jpg");
    }

    @Test
    void shouldKeepOldPhotoWhenDatabaseFails() {
        UUID id = UUID.randomUUID();
        Coffee coffee = new Coffee("Latte", "Cremoso", new BigDecimal("11.50"));
        coffee.setPhotoFilename("old-photo.jpg");

        when(coffeeRepository.findById(id)).thenReturn(Optional.of(coffee));
        when(photoStorage.save(JPEG, "jpg")).thenReturn("new-photo.jpg");
        when(coffeeRepository.save(coffee)).thenThrow(new IllegalStateException("Banco fora do ar"));

        assertThrows(IllegalStateException.class, () -> coffeeService.updatePhoto(id, JPEG));

        verify(photoStorage, never()).delete("old-photo.jpg");
    }
}
