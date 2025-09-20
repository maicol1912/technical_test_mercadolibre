package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<RoleEntity, UUID> {

    Optional<RoleEntity> findByName(RoleEntity.RoleNameEntity name);
}
