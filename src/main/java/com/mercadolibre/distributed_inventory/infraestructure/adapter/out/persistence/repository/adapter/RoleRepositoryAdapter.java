package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.port.out.RoleRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.RoleMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.RoleRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@AllArgsConstructor
public class RoleRepositoryAdapter implements RoleRepositoryPort {

    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    @Override
    public Optional<Role> findByName(String name) {
        return roleRepository.findByName(RoleEntity.RoleNameEntity.valueOf(name))
                .map(roleMapper::toDomain);
    }
}
