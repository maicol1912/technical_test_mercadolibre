package com.mercadolibre.distributed_inventory.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class InventoryUpdatedEvent extends DomainEvent {
    private UUID productId;
    private UUID storeId;
    private Integer quantity;
    private String operation;
    private Integer previousQuantity;
    private Instant timestamp;

    public InventoryUpdatedEvent(UUID productId, UUID storeId, Integer quantity,
                                 String operation, Integer previousQuantity) {
        this.productId = productId;
        this.storeId = storeId;
        this.quantity = quantity;
        this.operation = operation;
        this.previousQuantity = previousQuantity;
        this.timestamp = Instant.now();
    }
}