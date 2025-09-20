package com.mercadolibre.distributed_inventory.infraestructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
public class StoreAccessValidator {

    public void validateStoreAccess(UUID storeId) {
        UserPrincipal currentUser = getCurrentUser();

        if (!currentUser.canAccessStore(storeId)) {
            log.warn("User {} attempted to access store {} without permission",
                    currentUser.getUsername(), storeId);
            throw new AccessDeniedException("Access denied to store: " + storeId);
        }
    }

    public void validateStoreAccessForEmployee(UUID storeId) {
        UserPrincipal currentUser = getCurrentUser();

        if (currentUser.isEmployee() && !currentUser.canAccessStore(storeId)) {
            log.warn("Employee {} attempted to access different store {}",
                    currentUser.getUsername(), storeId);
            throw new AccessDeniedException("Employees can only access their assigned store");
        }
    }

    public UserPrincipal getCurrentUser() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserPrincipal) {
            return (UserPrincipal) principal;
        }
        throw new AccessDeniedException("No authenticated user found");
    }

    public UUID getCurrentUserStoreId() {
        return getCurrentUser().getStoreId();
    }

    public boolean isCurrentUserAdmin() {
        return getCurrentUser().isAdmin();
    }
}
