package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import jakarta.annotation.Nullable;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<ProductEntity, UUID> {
    @Override
    Page<ProductEntity> findAll(@NonNull Pageable pageable);
    Optional<ProductEntity> findByName(String name);
    Optional<ProductEntity> findBySku(String sku);
}
