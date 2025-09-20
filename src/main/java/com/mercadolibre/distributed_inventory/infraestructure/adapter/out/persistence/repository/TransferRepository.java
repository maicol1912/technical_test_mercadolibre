package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.TransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TransferRepository extends JpaRepository<TransferEntity, UUID> {

    @Query("SELECT t FROM TransferEntity t WHERE t.fromStore.id = :storeId")
    List<TransferEntity> findByFromStoreId(@Param("storeId") UUID storeId);

    @Query("SELECT t FROM TransferEntity t WHERE t.toStore.id = :storeId")
    List<TransferEntity> findByToStoreId(@Param("storeId") UUID storeId);

    @Query("SELECT t FROM TransferEntity t WHERE t.product.id = :productId")
    List<TransferEntity> findByProductId(@Param("productId") UUID productId);

    List<TransferEntity> findByStatus(TransferEntity.Status status);

    @Query("SELECT t FROM TransferEntity t WHERE " +
            "(:storeId IS NULL OR t.fromStore.id = :storeId OR t.toStore.id = :storeId) AND " +
            "(:productId IS NULL OR t.product.id = :productId) AND " +
            "(:status IS NULL OR t.status = :status) " +
            "ORDER BY t.createdAt DESC")
    List<TransferEntity> findByFilters(@Param("storeId") UUID storeId,
                                       @Param("productId") UUID productId,
                                       @Param("status") TransferEntity.Status status);
}
