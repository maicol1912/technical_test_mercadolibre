package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity;

import com.mercadolibre.distributed_inventory.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_reservation_order_ref", columnList = "order_ref"),
        @Index(name = "idx_reservation_product_store", columnList = "product_id, store_id"),
        @Index(name = "idx_reservation_expires_at", columnList = "expires_at")
})
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ReservationEntity extends AuditableEntity {

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "qty", nullable = false)
    private Integer qty;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    @Column(name = "order_ref", nullable = false)
    private String orderRef;

    @Column(name = "customer_id")
    private String customerId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public enum Status {
        ACTIVE, COMMITTED, CANCELLED, EXPIRED,EXTENDED,PARTIAL
    }
}

