package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    Optional<User> findByUsername(String username);
    Optional<User> findById(UUID id);
    User save(User user);
    void delete(UUID id);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findActiveUsersByRole(String role);
    List<User> findActiveUsersByStoreId(UUID storeId);
}
