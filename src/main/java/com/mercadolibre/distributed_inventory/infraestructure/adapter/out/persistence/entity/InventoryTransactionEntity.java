package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity;

import com.mercadolibre.distributed_inventory.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.UUID;

@Entity
@Table(name = "inventory_transactions", indexes = {
        @Index(name = "idx_transaction_inventory_item", columnList = "inventory_item_id"),
        @Index(name = "idx_transaction_product_store", columnList = "product_id, store_id"),
        @Index(name = "idx_transaction_type", columnList = "type"),
        @Index(name = "idx_transaction_created_at", columnList = "created_at")
})
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class InventoryTransactionEntity extends AuditableEntity {

    @Column(name = "inventory_item_id")
    private UUID inventoryItemId;

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "store_id", nullable = false)
    private UUID storeId;

    @Column(name = "type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TransactionType type;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "balance_after", nullable = false)
    private Integer balanceAfter;

    @Column(name = "actor", nullable = false)
    private String actor;

    @Column(name = "reference_id")
    private String referenceId;

    @Column(name = "notes")
    private String notes;

    public enum TransactionType {
        ADJUST_INCREASE, ADJUST_DECREASE, RESERVE, RELEASE, SALE, RESTOCK, TRANSFER_OUT, TRANSFER_IN
    }
}