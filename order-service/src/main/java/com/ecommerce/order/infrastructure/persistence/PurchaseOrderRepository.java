package com.ecommerce.order.infrastructure.persistence;

import com.ecommerce.order.domain.model.PurchaseOrder;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    @EntityGraph(attributePaths = "items")
    List<PurchaseOrder> findAllByCustomerUsernameOrderByCreatedAtDesc(String customerUsername);

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<PurchaseOrder> findById(Long purchaseOrderIdentifier);
}
