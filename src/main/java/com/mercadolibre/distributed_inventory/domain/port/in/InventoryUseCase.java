package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.StockAvailability;

import java.util.List;
import java.util.UUID;

public interface InventoryUseCase {
    InventoryItem adjustStock(UUID storeId, UUID productId, int qty, String actor, String referenceId);
    InventoryItem restock(UUID storeId, UUID productId, int qty, String actor,String referenceId);
    StockAvailability getStockAvailability(UUID productId, UUID storeId);
    List<InventoryItem> listInventoryByStore(UUID storeId);
    List<InventoryItem> listLowStockItems(UUID storeId, int threshold);

}
