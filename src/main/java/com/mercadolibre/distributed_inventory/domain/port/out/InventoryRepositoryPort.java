package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InventoryRepositoryPort {
    InventoryItem save(InventoryItem inventoryItem);
    InventoryItem saveWithLock(InventoryItem inventoryItem);
    List<InventoryItem> listInventoryByStore(UUID storeId);
    void delete(UUID inventoryItemId);
    List<InventoryItem>findLowStockItemsOrdered(UUID storeId,Integer threshold);
    void saveTransaction(InventoryTransaction transaction);
    Optional<InventoryItem> findByProductIdAndStoreId(UUID productId, UUID storeId);
    Optional<InventoryItem> findByProductIdAndStoreIdWithLock(UUID productId, UUID storeId);
    Optional<InventoryItem> findById(UUID inventoryItemId);
    PageResponse<InventoryItem> findAll(PageRequest pageRequest);
    StockAvailability getStockAvailability(UUID productId, UUID storeId);
}
