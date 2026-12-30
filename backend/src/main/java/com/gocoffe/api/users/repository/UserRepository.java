package com.gocoffe.api.users.repository;

import com.gocoffe.api.users.model.Role;
import com.gocoffe.api.users.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    Optional<User> findByEmail(String email);

    boolean existsByRole(Role role);

    List<User> findAllByOrderByNameAsc();

    boolean existsByEmail(String email);
}
