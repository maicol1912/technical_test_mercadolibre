package com.mercadolibre.distributed_inventory.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.UUID;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class TransferCompletedEvent extends DomainEvent {
    private UUID transferId;
    private UUID fromStoreId;
    private UUID toStoreId;
    private UUID productId;
    private Integer quantity;

    @Override
    public String getEventType() {
        return "TRANSFER_COMPLETED";
    }
}
