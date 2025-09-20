package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, UUID> {
    Page<CategoryEntity> findAll(Pageable pageable);
    Optional<CategoryEntity> findByName(String name);
}
