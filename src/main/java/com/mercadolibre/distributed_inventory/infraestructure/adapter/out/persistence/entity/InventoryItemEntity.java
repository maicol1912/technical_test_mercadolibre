package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity;

import com.mercadolibre.distributed_inventory.domain.model.SyncStatus;
import com.mercadolibre.distributed_inventory.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "inventory_items",
        uniqueConstraints = @UniqueConstraint(columnNames = {"product_id", "store_id"}))
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryItemEntity extends AuditableEntity {

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    @Column(name = "on_hand", nullable = false)
    private Integer onHand = 0;

    @Column(name = "available", nullable = false)
    private Integer available = 0;

    @Column(name = "reserved", nullable = false)
    private Integer reserved = 0;

    @Column(name = "committed", nullable = false)
    private Integer committed = 0;

    @Column(name = "in_transit", nullable = false)
    private Integer inTransit = 0;

    @Version
    private Long version;

    @Column(name = "last_sync_at")
    private Instant lastSyncAt;

    @Column(name = "sync_status")
    @Enumerated(EnumType.STRING)
    private SyncStatus syncStatus = SyncStatus.SYNCED;
}
