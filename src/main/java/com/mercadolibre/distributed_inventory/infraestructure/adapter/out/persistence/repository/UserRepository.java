package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository;

import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    @Query("SELECT u FROM UserEntity u WHERE u.username = :username")
    Optional<UserEntity> findByUsername(@Param("username") String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE u.storeId = :storeId AND u.isActive = true")
    List<UserEntity> findActiveUsersByStoreId(@Param("storeId") UUID storeId);

    @Query("SELECT u FROM UserEntity u JOIN u.role r WHERE r.name = :roleName AND u.isActive = true")
    List<UserEntity> findActiveUsersByRole(@Param("roleName") RoleEntity.RoleNameEntity roleName);
}