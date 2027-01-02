package com.gocoffe.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

public class ActiveUserFilter extends OncePerRequestFilter {

    private final UserDetailsService userDetailsService;
    private final SecurityContextLogoutHandler logoutHandler =
            new SecurityContextLogoutHandler();

    public ActiveUserFilter(UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && !isStillValid(authentication)) {
            logoutHandler.logout(request, response, authentication);
        }

        filterChain.doFilter(request, response);
    }


    private boolean isStillValid(Authentication authentication) {
        try {
            UserDetails user = userDetailsService
                    .loadUserByUsername(authentication.getName());

            return user.isEnabled()
                    && authentication.getAuthorities().containsAll(user.getAuthorities());

        } catch (UsernameNotFoundException exception) {
            return false;
        }

    }
}
