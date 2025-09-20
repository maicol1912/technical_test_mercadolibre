package com.mercadolibre.distributed_inventory.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class StockReservedEvent extends DomainEvent {
    private UUID reservationId;
    private UUID productId;
    private UUID storeId;
    private Integer quantity;
    private String orderRef;
    private String customerId;
    private Instant expiresAt;

    public StockReservedEvent(UUID reservationId, UUID productId, UUID storeId,
                              Integer quantity, Integer ttlMinutes, String customerId) {
        this.reservationId = reservationId;
        this.productId = productId;
        this.storeId = storeId;
        this.quantity = quantity;
        this.customerId = customerId;
        this.expiresAt = Instant.now().plusSeconds(ttlMinutes * 60);
    }

    public StockReservedEvent(UUID reservationId, UUID productId, UUID storeId,
                              Integer quantity, String orderRef) {
        this.reservationId = reservationId;
        this.productId = productId;
        this.storeId = storeId;
        this.quantity = quantity;
        this.orderRef = orderRef;
    }
}