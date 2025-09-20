package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.*;
import org.springframework.stereotype.Component;

@Component
public class InventoryMapper {

    public InventoryResponseDTO domainToResponse(InventoryItem inventory) {
        return InventoryResponseDTO.builder()
                .id(inventory.getId())
                .productId(inventory.getProductId())
                .storeId(inventory.getStoreId())
                .onHand(inventory.getOnHand())
                .available(inventory.getAvailable())
                .reserved(inventory.getReserved())
                .committed(inventory.getCommitted())
                .inTransit(inventory.getInTransit())
                .syncStatus(inventory.getSyncStatus() != null ? inventory.getSyncStatus().name() : "UNKNOWN")
                .lastSyncAt(inventory.getLastSyncAt())
                .lastUpdated(inventory.getUpdatedAt())
                .build();
    }

    public StockAvailabilityResponseDTO stockAvailabilityToResponse(StockAvailability availability) {
        return StockAvailabilityResponseDTO.builder()
                .productId(availability.getProductId())
                .storeId(availability.getStoreId())
                .available(availability.getAvailable())
                .reserved(availability.getReserved())
                .total(availability.getTotal())
                .syncStatus(availability.getSyncStatus() != null ? availability.getSyncStatus().name() : "UNKNOWN")
                .lastUpdated(availability.getLastUpdated())
                .isLowStock(availability.isLowStock(10))
                .isOutOfStock(availability.isOutOfStock())
                .availabilityRatio(availability.getAvailabilityRatio())
                .build();
    }
}