package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
public class User {
    private UUID id;
    private String username;
    private String email;
    private String password;
    private Role role;
    private UUID storeId;
    private boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;

    public boolean isAdmin() {
        return role.getName() == Role.RoleName.ADMIN;
    }

    public boolean isEmployee() {
        return role.getName() == Role.RoleName.EMPLOYEE;
    }

    public boolean canAccessStore(UUID storeId) {
        if (isAdmin()) return true;
        return this.storeId != null && this.storeId.equals(storeId);
    }
}