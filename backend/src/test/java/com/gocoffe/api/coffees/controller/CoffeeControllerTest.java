package com.gocoffe.api.coffees.controller;

import com.gocoffe.api.coffees.dto.CoffeeResponse;
import com.gocoffe.api.coffees.service.CoffeeService;
import com.gocoffe.api.security.CurrentUserDetailsConfiguration;
import com.gocoffe.api.security.LoginAttemptService;
import com.gocoffe.api.security.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CoffeeController.class)
@Import({SecurityConfig.class, LoginAttemptService.class, CurrentUserDetailsConfiguration.class})
public class CoffeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CoffeeService coffeeService;

    @Test
    void shouldReturnMenu() throws Exception {
        UUID id = UUID.randomUUID();
        CoffeeResponse espresso = new CoffeeResponse(id, "Espresso", null, new BigDecimal("5.50"), null);

        when(coffeeService.findMenu()).thenReturn(List.of(espresso));

        mockMvc.perform(get("/api/coffees")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].name").value("Espresso"))
                .andExpect(jsonPath("$[0].price").value(5.50));
    }
}
