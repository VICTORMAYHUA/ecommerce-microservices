package com.ecommerce.order.domain.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Orden de compra (raíz del agregado). El total se calcula siempre desde sus líneas.
 */
@Entity
@Table(name = "purchase_orders")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PurchaseOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_username", nullable = false, length = 50)
    private String customerUsername;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseOrderStatus status;

    @Column(name = "total_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public PurchaseOrder(String customerUsername) {
        this.customerUsername = customerUsername;
        this.status = PurchaseOrderStatus.CREATED;
        this.totalAmount = BigDecimal.ZERO;
    }

    public void addItem(PurchaseOrderItem purchaseOrderItem) {
        purchaseOrderItem.assignToPurchaseOrder(this);
        items.add(purchaseOrderItem);
        totalAmount = totalAmount.add(purchaseOrderItem.getSubtotal());
    }

    public List<PurchaseOrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean belongsTo(String username) {
        return customerUsername.equals(username);
    }

    @PrePersist
    protected void assignCreationDate() {
        this.createdAt = Instant.now();
    }
}
