package com.gocoffe.api.coffee.controller;

import com.gocoffe.api.coffee.dto.AdminCoffeeResponse;
import com.gocoffe.api.coffee.dto.CreateCoffeeRequest;
import com.gocoffe.api.coffee.service.CoffeeService;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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

        CreateCoffeeRequest request = new CreateCoffeeRequest(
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
        CreateCoffeeRequest request = new CreateCoffeeRequest(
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
}
