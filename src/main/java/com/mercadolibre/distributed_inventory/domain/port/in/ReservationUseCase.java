package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;

import java.util.UUID;

public interface ReservationUseCase {
    InventoryItem reserveStock(UUID storeId, UUID productId, int qty, String orderRef);
    InventoryItem releaseStock(UUID storeId, UUID productId, int qty, String orderRef);
    InventoryItem confirmSale(UUID storeId, UUID productId, int qty, String orderRef);
}
