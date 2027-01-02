package com.gocoffe.api.users.service;

import com.gocoffe.api.common.ConflictException;
import com.gocoffe.api.common.ResourceNotFoundException;
import com.gocoffe.api.users.dto.CreateUserRequest;
import com.gocoffe.api.users.dto.CurrentUserResponse;
import com.gocoffe.api.users.dto.UpdateUserRequest;
import com.gocoffe.api.users.dto.UserResponse;
import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import com.gocoffe.api.users.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    private static final String DUPLICATED_EMAIL =
            "Já existe um usuário cadastrado com este e-mail.";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;

    }


    public List<UserResponse> findAll() {
        List<UserResponse> users = userRepository.findAllByOrderByNameAsc()
                .stream().map(UserResponse::from).toList();

        return users;
    }


    @Transactional
    public UserResponse create(CreateUserRequest request) {

        if (this.userRepository.existsByEmail(request.email())) {
            throw new ConflictException(DUPLICATED_EMAIL);
        }

        String encodedPassword = this.passwordEncoder.encode(request.password());

        try {
            var user = new User(
                    request.name(),
                    request.email(),
                    encodedPassword,
                    request.role()
            );

            var savedUser = this.userRepository.saveAndFlush(user);

            return UserResponse.from(savedUser);

        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException(DUPLICATED_EMAIL);
        }
    }

    @Transactional
    public UserResponse update(UUID id, UpdateUserRequest request) {
        List<User> activeAdmins =
                userRepository.findByRoleAndActiveTrueOrderById(Role.ADMIN);

        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado."
                ));

        boolean staysActiveAdmin =
                request.role() == Role.ADMIN && request.active();

        if (!staysActiveAdmin
                && activeAdmins.size() == 1
                && activeAdmins.stream()
                .anyMatch(admin -> admin.getId().equals(id))) {

            throw new ConflictException(
                    "Deve existir pelo menos um administrador ativo."
            );
        }

        user.setName(request.name());
        user.setEmail(request.email());
        user.setRole(request.role());
        user.setActive(request.active());

        try {
            var saved = userRepository.saveAndFlush(user);
            return UserResponse.from(saved);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException(DUPLICATED_EMAIL);
        }

    }

    public CurrentUserResponse findCurrent(String email) {
        return userRepository.findByEmail(email).map(CurrentUserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Usuário não encontrado"
                ));
    }

}
