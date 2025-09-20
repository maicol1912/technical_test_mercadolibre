package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.*;
import org.springframework.stereotype.Component;

@Component
public class InventoryPersistenceMapper {

    public InventoryItem entityToDomain(InventoryItemEntity entity) {
        return InventoryItem.builder()
                .id(entity.getId())
                .productId(entity.getProductId())
                .storeId(entity.getStoreId())
                .onHand(entity.getOnHand())
                .available(entity.getAvailable())
                .reserved(entity.getReserved())
                .committed(entity.getCommitted())
                .inTransit(entity.getInTransit())
                .version(entity.getVersion())
                .syncStatus(mapSyncStatus(entity.getSyncStatus()))
                .lastSyncAt(entity.getLastSyncAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public InventoryItemEntity domainToEntity(InventoryItem domain) {
        return InventoryItemEntity.builder()
                .id(domain.getId())
                .productId(domain.getProductId())
                .storeId(domain.getStoreId())
                .onHand(domain.getOnHand())
                .available(domain.getAvailable())
                .reserved(domain.getReserved())
                .committed(domain.getCommitted())
                .inTransit(domain.getInTransit())
                .version(domain.getVersion())
                .syncStatus(mapSyncStatusToEntity(domain.getSyncStatus()))
                .lastSyncAt(domain.getLastSyncAt())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    public InventoryTransaction transactionEntityToDomain(InventoryTransactionEntity entity) {
        return InventoryTransaction.builder()
                .id(entity.getId())
                .inventoryItemId(entity.getInventoryItemId())
                .productId(entity.getProductId())
                .storeId(entity.getStoreId())
                .type(mapTransactionType(entity.getType()))
                .quantity(entity.getQuantity())
                .balanceAfter(entity.getBalanceAfter())
                .actor(entity.getActor())
                .referenceId(entity.getReferenceId())
                .notes(entity.getNotes())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public InventoryTransactionEntity transactionDomainToEntity(InventoryTransaction domain) {
        return InventoryTransactionEntity.builder()
                .id(domain.getId())
                .inventoryItemId(domain.getInventoryItemId())
                .productId(domain.getProductId())
                .storeId(domain.getStoreId())
                .type(mapTransactionTypeToEntity(domain.getType()))
                .quantity(domain.getQuantity())
                .balanceAfter(domain.getBalanceAfter())
                .actor(domain.getActor())
                .referenceId(domain.getReferenceId())
                .notes(domain.getNotes())
                .createdAt(domain.getCreatedAt())
                .build();
    }

    private SyncStatus mapSyncStatus(SyncStatus entityStatus) {
        if (entityStatus == null) return SyncStatus.SYNCED;
        return switch (entityStatus) {
            case SYNCED -> SyncStatus.SYNCED;
            case PENDING_SYNC -> SyncStatus.PENDING_SYNC;
            case SYNC_FAILED -> SyncStatus.SYNC_FAILED;
            case CONFLICT -> SyncStatus.CONFLICT;
        };
    }

    private SyncStatus mapSyncStatusToEntity(SyncStatus domainStatus) {
        if (domainStatus == null) return SyncStatus.SYNCED;
        return switch (domainStatus) {
            case SYNCED -> SyncStatus.SYNCED;
            case PENDING_SYNC -> SyncStatus.PENDING_SYNC;
            case SYNC_FAILED -> SyncStatus.SYNC_FAILED;
            case CONFLICT -> SyncStatus.CONFLICT;
        };
    }

    private InventoryTransaction.TransactionType mapTransactionType(InventoryTransactionEntity.TransactionType entityType) {
        if (entityType == null) return null;
        return switch (entityType) {
            case ADJUST_INCREASE -> InventoryTransaction.TransactionType.ADJUST_INCREASE;
            case ADJUST_DECREASE -> InventoryTransaction.TransactionType.ADJUST_DECREASE;
            case RESERVE -> InventoryTransaction.TransactionType.RESERVE;
            case RELEASE -> InventoryTransaction.TransactionType.RELEASE;
            case SALE -> InventoryTransaction.TransactionType.SALE;
            case RESTOCK -> InventoryTransaction.TransactionType.RESTOCK;
            case TRANSFER_OUT -> InventoryTransaction.TransactionType.TRANSFER_OUT;
            case TRANSFER_IN -> InventoryTransaction.TransactionType.TRANSFER_IN;
        };
    }

    private InventoryTransactionEntity.TransactionType mapTransactionTypeToEntity(InventoryTransaction.TransactionType domainType) {
        if (domainType == null) return null;
        return switch (domainType) {
            case ADJUST_INCREASE -> InventoryTransactionEntity.TransactionType.ADJUST_INCREASE;
            case ADJUST_DECREASE -> InventoryTransactionEntity.TransactionType.ADJUST_DECREASE;
            case RESERVE -> InventoryTransactionEntity.TransactionType.RESERVE;
            case RELEASE -> InventoryTransactionEntity.TransactionType.RELEASE;
            case SALE -> InventoryTransactionEntity.TransactionType.SALE;
            case RESTOCK -> InventoryTransactionEntity.TransactionType.RESTOCK;
            case TRANSFER_OUT -> InventoryTransactionEntity.TransactionType.TRANSFER_OUT;
            case TRANSFER_IN -> InventoryTransactionEntity.TransactionType.TRANSFER_IN;
        };
    }
}