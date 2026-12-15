package com.ecommerce.product.domain.model;

import com.ecommerce.product.domain.exception.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Producto del catálogo. Las reglas de negocio sobre el stock viven en la propia entidad.
 */
@Entity
@Table(name = "products")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity;

    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    /** Bloqueo optimista: evita que dos órdenes descuenten el mismo stock a la vez. */
    @Version
    private Long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public void updateDetails(String newName, String newDescription, BigDecimal newUnitPrice, Integer newStockQuantity) {
        this.name = newName;
        this.description = newDescription;
        this.unitPrice = newUnitPrice;
        this.stockQuantity = newStockQuantity;
    }

    public void decreaseStock(int quantityToDecrease) {
        if (quantityToDecrease <= 0) {
            throw new IllegalArgumentException("La cantidad a descontar debe ser mayor que cero");
        }
        if (stockQuantity < quantityToDecrease) {
            throw new InsufficientStockException(id, stockQuantity, quantityToDecrease);
        }
        this.stockQuantity = stockQuantity - quantityToDecrease;
    }

    public void deactivate() {
        this.active = false;
    }

    @PrePersist
    protected void assignCreationDates() {
        Instant currentInstant = Instant.now();
        this.createdAt = currentInstant;
        this.updatedAt = currentInstant;
    }

    @PreUpdate
    protected void assignUpdateDate() {
        this.updatedAt = Instant.now();
    }
}
