package com.gocoffe.api.coffees.model;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "coffees")
public class Coffee {

    protected Coffee() {
    }

    public Coffee(String name, String description, BigDecimal price) {
        this.name = validateName(name);
        this.description = normalizeDescription(description);
        this.price = validatePrice(price);
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal price;

    @Column(name = "photo_filename")
    private String photoFilename;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getPhotoFilename() {
        return photoFilename;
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

    public void setDescription(String description) {
        this.description = normalizeDescription(description);
    }

    public void setPrice(BigDecimal price) {
        this.price = validatePrice(price);
    }

    public void setPhotoFilename(String photoFilename) {
        this.photoFilename = photoFilename;
    }

    public void setActive(boolean active) {
        this.active = active;
    }


    // ============ Method private =================

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero");
        }

        if (price.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("O preço deve ter no máximo 2 casas decimais.");
        }

        return price;
    }

    private static String validateName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome não pode ser nulo ou vazio");
        }

        String trimmed = name.strip();

        if (trimmed.length() > 100) {
            throw new IllegalArgumentException("O nome deve ter no máximo 100 caracteres.");
        }
        return trimmed;
    }

    private static String normalizeDescription(String description) {
        if (description == null || description.isBlank()) {
            return null;
        }

        // Remova os espaços do começo e do final da descrição
        String trimmed = description.strip();

        if (trimmed.length() > 500) {
            throw new IllegalArgumentException(
                    "A descrição deve ter no máximo 500 caracteres."
            );
        }

        return trimmed;
    }
}
