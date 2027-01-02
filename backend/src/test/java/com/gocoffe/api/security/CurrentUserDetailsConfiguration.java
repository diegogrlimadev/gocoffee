package com.gocoffe.api.security;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

// Nos testes sem banco, trata a pessoa do @WithMockUser como cadastrada e ativa.
@TestConfiguration
public class CurrentUserDetailsConfiguration {

    @Bean
    UserDetailsService currentUserDetailsService() {
        return email -> (UserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
