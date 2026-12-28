package com.gocoffe.api.coffee.controller;

import com.gocoffe.api.coffee.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffee.dto.CoffeeRequest;
import com.gocoffe.api.coffee.service.CoffeeService;
import com.gocoffe.api.common.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AdminCoffeeController.class)
public class AdminCoffeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private CoffeeService coffeeService;

    @Test
    void shouldReturn201CreatedWhenCoffeeIsValid() throws Exception {

        CoffeeRequest request = new CoffeeRequest(
                "Expresso",
                null,
                new BigDecimal("8.50")
        );

        UUID id = UUID.randomUUID();

        AdminCoffeeResponse espresso = new AdminCoffeeResponse(
                id,
                "Expresso",
                null,
                new BigDecimal("8.50"),
                null,
                true
        );

        when(coffeeService.create(request)).thenReturn(espresso);

        mockMvc.perform(post("/api/admin/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Expresso"))
                .andExpect(jsonPath("$.price").value(8.50))
                .andExpect(jsonPath("$.active").value(true));
    }

    @Test
    void shouldReturn400WhenRequestIsInvalid() throws Exception {
        CoffeeRequest request = new CoffeeRequest(
                null,
                null,
                new BigDecimal("-8.50")
        );

        mockMvc.perform(post("/api/admin/coffees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("O nome é obrigatório."))
                .andExpect(jsonPath("$.errors.price").value("O preço deve ser maior que zero."));

        verify(coffeeService, never()).create(any());
    }

    @Test
    void shouldReturnInactiveCoffeesInList() throws Exception {
        AdminCoffeeResponse americano = new AdminCoffeeResponse(
                UUID.randomUUID(),
                "Americano",
                null,
                new BigDecimal("7.00"),
                null,
                false
        );

        when(coffeeService.findAll()).thenReturn(List.of(americano));

        mockMvc.perform(get("/api/admin/coffees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Americano"))
                .andExpect(jsonPath("$[0].active").value(false));
    }

    @Test
    void shouldUpdateCoffee() throws Exception {
        UUID id = UUID.randomUUID();
        CoffeeRequest request = new CoffeeRequest(
                "Latte Grande",
                "Cremoso",
                new BigDecimal("14.00")
        );
        AdminCoffeeResponse latte = new AdminCoffeeResponse(
                id,
                "Latte Grande",
                "Cremoso",
                new BigDecimal("14.00"),
                null,
                true
        );

        when(coffeeService.update(id, request)).thenReturn(latte);

        mockMvc.perform(put("/api/admin/coffees/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Latte Grande"))
                .andExpect(jsonPath("$.description").value("Cremoso"))
                .andExpect(jsonPath("$.price").value(14.00));
    }

    @Test
    void shouldReturn404WhenCoffeeDoesNotExist() throws Exception {
        UUID id = UUID.randomUUID();
        CoffeeRequest request = new CoffeeRequest(
                "Latte Grande",
                "Cremoso",
                new BigDecimal("14.00")
        );

        when(coffeeService.update(id, request))
                .thenThrow(new ResourceNotFoundException("Café não encontrado."));

        mockMvc.perform(put("/api/admin/coffees/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Café não encontrado."));
    }

    @Test
    void shouldDeactivateCoffee() throws Exception {
        UUID id = UUID.randomUUID();
        AdminCoffeeResponse latte = new AdminCoffeeResponse(
                id,
                "Latte",
                "Cremoso",
                new BigDecimal("11.50"),
                null,
                false
        );

        when(coffeeService.updateActive(id, false)).thenReturn(latte);

        mockMvc.perform(patch("/api/admin/coffees/{id}/active", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void shouldReturn400WhenActiveIsMissing() throws Exception {
        mockMvc.perform(patch("/api/admin/coffees/{id}/active", UUID.randomUUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.active").value("Informe se o café está ativo."));

        verify(coffeeService, never()).updateActive(any(), anyBoolean());
    }

    @Test
    void shouldReturn404WhenUpdatingActiveOfMissingCoffee() throws Exception {
        UUID id = UUID.randomUUID();

        when(coffeeService.updateActive(id, false))
                .thenThrow(new ResourceNotFoundException("Café não encontrado."));

        mockMvc.perform(patch("/api/admin/coffees/{id}/active", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"active\": false}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Café não encontrado."));
    }
}
