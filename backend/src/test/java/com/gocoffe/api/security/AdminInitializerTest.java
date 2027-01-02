package com.gocoffe.api.security;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminInitializerTest {

    private static final String EMAIL = "admin@gocoffe.test";
    private static final String PASSWORD = "senha-teste1";

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldCreateAdminWithEncodedPassword() {
        when(passwordEncoder.encode(PASSWORD)).thenReturn("hash-gerado");

        run(EMAIL, PASSWORD);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertEquals(EMAIL, captor.getValue().getEmail());
        assertEquals("hash-gerado", captor.getValue().getPasswordHash());
        assertEquals(Role.ADMIN, captor.getValue().getRole());
    }

    @Test
    void shouldDoNothingWhenAdminAlreadyExists() {
        when(userRepository.existsByRole(Role.ADMIN)).thenReturn(true);

        run(EMAIL, PASSWORD);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldStartWithoutAdminWhenVariablesAreMissing() {
        run("", "");
        run(EMAIL, "");
        run("", PASSWORD);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldStopWhenPasswordIsTooShort() {
        assertThrows(IllegalStateException.class, () -> run(EMAIL, "senha-curta"));

        verify(userRepository, never()).save(any());
    }

    private void run(String email, String password) {
        new AdminInitializer(userRepository, passwordEncoder, email, password).run(null);
    }
}
