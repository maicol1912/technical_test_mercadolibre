package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Builder
@Data
public class InventoryTransaction {
    private UUID id;
    private UUID inventoryItemId;
    private UUID productId;
    private UUID storeId;
    private TransactionType type;
    private Integer quantity;
    private Integer balanceAfter;
    private String actor;
    private String referenceId;
    private String notes;
    private LocalDateTime createdAt;

    public enum TransactionType {
        ADJUST_INCREASE, ADJUST_DECREASE, RESERVE, RELEASE, SALE, RESTOCK, TRANSFER_OUT, TRANSFER_IN
    }
}
