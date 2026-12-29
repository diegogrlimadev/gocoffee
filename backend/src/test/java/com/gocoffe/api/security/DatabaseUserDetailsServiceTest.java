package com.gocoffe.api.security;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DatabaseUserDetailsServiceTest {

    private static final String EMAIL = "ana@cafe.com";
    private static final String HASH = "hash-de-teste";

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DatabaseUserDetailsService userDetailsService;

    @Test
    void shouldConvertUserToUserDetails() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new User("Ana", EMAIL, HASH, Role.ADMIN)));

        UserDetails details = userDetailsService.loadUserByUsername(EMAIL);

        assertEquals(EMAIL, details.getUsername());
        assertEquals(HASH, details.getPassword());
        assertEquals(1, details.getAuthorities().size());
        assertEquals("ROLE_ADMIN", details.getAuthorities().iterator().next().getAuthority());
        assertTrue(details.isEnabled());
    }

    @Test
    void shouldNormalizeEmailBeforeSearching() {
        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(new User("Ana", EMAIL, HASH, Role.EMPLOYEE)));

        assertEquals(EMAIL, userDetailsService.loadUserByUsername("  Ana@Cafe.COM ").getUsername());
    }

    @Test
    void shouldDisableInactiveUser() {
        User user = new User("Ana", EMAIL, HASH, Role.ADMIN);
        user.setActive(false);
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));

        assertFalse(userDetailsService.loadUserByUsername(EMAIL).isEnabled());
    }

    @Test
    void shouldThrowExceptionWithoutExposingEmailWhenUserDoesNotExist() {
        when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.empty());

        UsernameNotFoundException exception = assertThrows(UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(EMAIL));

        assertFalse(exception.getMessage().contains(EMAIL));
    }
}
