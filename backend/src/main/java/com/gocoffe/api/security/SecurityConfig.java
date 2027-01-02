package com.gocoffe.api.security;

import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, LoginAttemptService loginAttemptService, UserDetailsService userDetailsService) throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(HttpMethod.GET,
                        "/api/coffees", "/api/photos/**").permitAll()
                .requestMatchers("/api/staff/**")
                .hasAnyRole("EMPLOYEE", "ADMIN")
                .requestMatchers("/api/admin/**")
                .hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/me").authenticated()
                .anyRequest().denyAll()
        );

        http.exceptionHandling(exceptions ->
                exceptions.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)
                )
        );

        http.formLogin(form -> form
                .loginProcessingUrl("/api/login")
                .usernameParameter("email")
                .successHandler((request, response, authentication) -> {
                    String email = authentication.getName();
                    String ip = request.getRemoteAddr();

                    loginAttemptService.recordSuccess(email, ip);

                    response.setStatus(HttpStatus.NO_CONTENT.value());
                })
                .failureHandler((request, response, exception) -> {
                    String email = request.getParameter("email");
                    String ip = request.getRemoteAddr();
                    if (email != null) {
                        loginAttemptService.recordFailure(email, ip);
                    }

                    response.setStatus(HttpStatus.UNAUTHORIZED.value());
                })
                .permitAll()
        );

        http.logout(logout -> logout
                .logoutUrl("/api/logout")
                .logoutSuccessHandler(
                        new HttpStatusReturningLogoutSuccessHandler(
                                HttpStatus.NO_CONTENT
                        )
                )
        );

        http.csrf(csrf -> csrf.spa());

        http.addFilterBefore(
                new LoginRateLimitFilter(loginAttemptService),
                UsernamePasswordAuthenticationFilter.class
        );

        http.addFilterBefore(
                new ActiveUserFilter(userDetailsService),
                AnonymousAuthenticationFilter.class
        );


        return http.build();
    }


    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
}
