package com.mercadolibre.distributed_inventory.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class StockReleasedEvent extends DomainEvent {
    private UUID reservationId;
    private UUID productId;
    private UUID storeId;
    private Integer quantity;
    private String reason;
}
