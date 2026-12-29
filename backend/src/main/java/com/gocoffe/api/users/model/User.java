package com.gocoffe.api.users.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(unique = true, nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", length = 255, nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected User() {
    }

    public User(String name, String email, String passwordHash, Role role) {
        this.name = validateName(name);
        this.email = normalizeEmail(email);
        this.passwordHash = validatePasswordHash(passwordHash);
        this.role = validateRole(role);
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = validatePasswordHash(passwordHash);
    }

    public void setRole(Role role) {
        this.role = validateRole(role);
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    // ============ Method private =================

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser nulo ou vazio.");
        }

        // Tira os espaços antes de medir: "A  " tem só uma letra.
        String normalized = name.strip();

        if (normalized.length() < 2 || normalized.length() > 100) {
            throw new IllegalArgumentException("O nome deve ter de 2 a 100 caracteres.");
        }

        return normalized;
    }

    private static String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("O e-mail não pode ser nulo ou vazio.");
        }

        String normalized = email.strip().toLowerCase(Locale.ROOT);

        if (normalized.length() > 254) {
            throw new IllegalArgumentException("O e-mail deve ter no máximo 254 caracteres.");
        }

        return normalized;
    }

    private static String validatePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("O hash da senha não pode ser nulo ou vazio.");
        }

        return passwordHash;
    }

    private static Role validateRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("O perfil não pode ser nulo.");
        }

        return role;
    }
}
