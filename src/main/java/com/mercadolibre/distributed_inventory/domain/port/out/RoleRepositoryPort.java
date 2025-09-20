package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.Role;

import java.util.Optional;

public interface RoleRepositoryPort {
    Optional<Role> findByName(String name);
}
