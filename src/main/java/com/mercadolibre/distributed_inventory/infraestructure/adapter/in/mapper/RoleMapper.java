package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper {

    public Role toDomain(RoleEntity roleEntity) {
        if (roleEntity == null) {
            return null;
        }

        return Role.builder()
                .id(roleEntity.getId())
                .name(mapRoleNameEntityToRoleName(roleEntity.getName()))
                .description(roleEntity.getDescription())
                .build();
    }

    public RoleEntity toEntity(Role role) {
        if (role == null) {
            return null;
        }

        return RoleEntity.builder()
                .id(role.getId())
                .name(mapRoleNameToRoleNameEntity(role.getName()))
                .description(role.getDescription())
                .build();
    }

    private Role.RoleName mapRoleNameEntityToRoleName(RoleEntity.RoleNameEntity roleNameEntity) {
        if (roleNameEntity == null) {
            return null;
        }
        return switch (roleNameEntity) {
            case ADMIN -> Role.RoleName.ADMIN;
            case EMPLOYEE -> Role.RoleName.EMPLOYEE;
        };
    }

    private RoleEntity.RoleNameEntity mapRoleNameToRoleNameEntity(Role.RoleName roleName) {
        if (roleName == null) {
            return null;
        }
        return switch (roleName) {
            case ADMIN -> RoleEntity.RoleNameEntity.ADMIN;
            case EMPLOYEE -> RoleEntity.RoleNameEntity.EMPLOYEE;
        };
    }
}