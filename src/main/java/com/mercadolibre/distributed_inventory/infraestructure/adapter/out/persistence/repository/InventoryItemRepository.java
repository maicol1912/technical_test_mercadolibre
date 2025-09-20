package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.InventoryItemEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InventoryItemRepository extends JpaRepository<InventoryItemEntity, UUID> {

    Optional<InventoryItemEntity> findByProductIdAndStoreId(UUID productId, UUID storeId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM InventoryItemEntity i WHERE i.productId = :productId AND i.storeId = :storeId")
    Optional<InventoryItemEntity> findByProductIdAndStoreIdWithLock(@Param("productId") UUID productId,
                                                                    @Param("storeId") UUID storeId);
    Page<InventoryItemEntity> findAll(Pageable pageable);
    @Query("SELECT i FROM InventoryItemEntity i WHERE i.storeId = :storeId ORDER BY i.available ASC")
    List<InventoryItemEntity> findInventoryByStoreIdOrderByAvailable(@Param("storeId") UUID storeId);
    @Query("SELECT i FROM InventoryItemEntity i WHERE i.storeId = :storeId AND i.available <= :threshold ORDER BY i.available ASC")
    List<InventoryItemEntity> findLowStockItemsOrdered(@Param("storeId") UUID storeId, @Param("threshold") Integer threshold);
}