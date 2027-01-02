package com.gocoffe.api.security;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${gocoffe.admin.email}") String email,
            @Value("${gocoffe.admin.password}") String password) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }

        if (email.isBlank() || password.isBlank()) {
            log.warn("Nenhum administrador cadastrado. Defina ADMIN_EMAIL e ADMIN_PASSWORD.");
            return;
        }

        if (password.length() < 12) {
            throw new IllegalStateException(
                    "A senha do administrador deve ter pelo menos 12 caracteres."
            );
        }

        User admin = new User(
                "Administrador",
                email,
                passwordEncoder.encode(password),
                Role.ADMIN
        );

        userRepository.save(admin);

        log.info("Administrador criado com sucesso.");
    }
}
