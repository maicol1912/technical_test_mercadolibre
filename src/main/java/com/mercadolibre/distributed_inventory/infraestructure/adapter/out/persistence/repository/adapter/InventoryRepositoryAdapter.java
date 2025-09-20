package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.exception.InventoryOperationException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.InventoryPersistenceMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ReservationMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.InventoryItemRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.InventoryTransactionRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryRepositoryAdapter implements InventoryRepositoryPort {

    private final InventoryItemRepository inventoryItemRepository;
    private final ReservationRepository reservationRepository;
    private final InventoryTransactionRepository transactionRepository;
    private final InventoryPersistenceMapper mapper;
    private final ReservationMapper reservationMapper;


    @Override
    public InventoryItem save(InventoryItem inventory) {
        log.debug("Saving inventory item for product {} at store {}",
                inventory.getProductId(), inventory.getStoreId());

        InventoryItemEntity entity = mapper.domainToEntity(inventory);
        InventoryItemEntity savedEntity = inventoryItemRepository.save(entity);

        return mapper.entityToDomain(savedEntity);
    }

    @Override
    public InventoryItem saveWithLock(InventoryItem inventoryItem) {
        if (inventoryItem.getId() == null) {
            return save(inventoryItem);
        }
        log.debug("Saving inventory item with lock for product {} at store {}",
                inventoryItem.getProductId(), inventoryItem.getStoreId());

        InventoryItemEntity entity = inventoryItemRepository.findById(inventoryItem.getId())
                .orElseThrow(() -> new NotFoundException("inventory", inventoryItem.getId().toString()));

        entity.setAvailable(inventoryItem.getAvailable());
        entity.setReserved(inventoryItem.getReserved());
        entity.setCommitted(inventoryItem.getCommitted());
        entity.setInTransit(inventoryItem.getInTransit());
        entity.setOnHand(inventoryItem.getOnHand());
        entity.setUpdatedAt(LocalDateTime.now());

        InventoryItemEntity savedEntity = inventoryItemRepository.save(entity);

        return mapper.entityToDomain(savedEntity);
    }

    @Override
    public List<InventoryItem> listInventoryByStore(UUID storeId) {
        return this.inventoryItemRepository.findInventoryByStoreIdOrderByAvailable(storeId)
                .stream().map(mapper::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void saveTransaction(InventoryTransaction transaction) {
        log.debug("Saving inventory transaction {}", transaction.getId());

        InventoryTransactionEntity entity = mapper.transactionDomainToEntity(transaction);
        transactionRepository.save(entity);
    }

    @Override
    public Optional<InventoryItem> findByProductIdAndStoreId(UUID productId, UUID storeId) {
        return inventoryItemRepository.findByProductIdAndStoreId(productId,storeId)
                .map(mapper::entityToDomain);
    }

    @Override
    public Optional<InventoryItem> findByProductIdAndStoreIdWithLock(UUID productId, UUID storeId) {
        return inventoryItemRepository.findByProductIdAndStoreIdWithLock(productId,storeId)
                .map(mapper::entityToDomain);
    }

    @Override
    public Optional<InventoryItem> findById(UUID inventoryItemId) {
        return Optional.empty();
    }

    @Override
    public PageResponse<InventoryItem> findAll(PageRequest pageRequest) {
        return null;
    }

    @Override
    public StockAvailability getStockAvailability(UUID productId, UUID storeId) {
        if (productId == null || storeId == null) {
            throw new IllegalArgumentException("Product ID and Store ID cannot be null");
        }

        Optional<InventoryItemEntity> inventoryItem =
                inventoryItemRepository.findByProductIdAndStoreId(productId, storeId);

        if (inventoryItem.isEmpty()) {
            throw new InventoryOperationException(String.format("Stock for productId: %s is not enough",productId));
        }

        InventoryItemEntity entity = inventoryItem.get();

        Integer activeReservations = reservationRepository
                .getTotalActiveReservations(productId, storeId, Instant.now());

        return StockAvailability.builder()
                .productId(entity.getProductId())
                .storeId(entity.getStoreId())
                .available(entity.getAvailable())
                .reserved(activeReservations != null ? activeReservations : 0)
                .total(entity.getOnHand())
                .committed(entity.getCommitted())
                .inTransit(entity.getInTransit())
                .syncStatus(entity.getSyncStatus())
                .lastUpdated(entity.getLastSyncAt() != null ?
                        entity.getLastSyncAt() :
                        entity.getUpdatedAt().atZone(ZoneOffset.UTC).toInstant())
                .build();
    }




    @Override
    public void delete(UUID inventoryItemId) {
        log.debug("Deleting inventory item {}", inventoryItemId);
        inventoryItemRepository.deleteById(inventoryItemId);
    }

    @Override
    public List<InventoryItem> findLowStockItemsOrdered(UUID storeId,Integer threshold) {
        return inventoryItemRepository.findLowStockItemsOrdered(storeId,threshold)
                .stream().map(mapper::entityToDomain)
                .collect(Collectors.toList());
    }
}