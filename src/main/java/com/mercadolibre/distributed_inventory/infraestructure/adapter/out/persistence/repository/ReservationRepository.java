package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ReservationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {
    Page<ReservationEntity> findAll(Pageable pageable);
    @Query("""
        SELECT COALESCE(SUM(r.qty), 0) 
        FROM ReservationEntity r 
        WHERE r.productId = :productId 
        AND r.storeId = :storeId 
        AND r.status = 'ACTIVE' 
        AND r.expiresAt > :now
        """)
    Integer getTotalActiveReservations(@Param("productId") UUID productId,
                                       @Param("storeId") UUID storeId,
                                       @Param("now") Instant now);

    @Query("SELECT r FROM ReservationEntity r WHERE r.orderRef = :orderRef " +
            "AND r.productId = :productId AND r.storeId = :storeId " +
            "AND r.status = 'ACTIVE' AND r.expiresAt > CURRENT_TIMESTAMP")
    Optional<ReservationEntity> findActiveReservationByOrderRefAndProductIdAndStoreId(
            @Param("orderRef") String orderRef,
            @Param("productId") UUID productId,
            @Param("storeId") UUID storeId);
}