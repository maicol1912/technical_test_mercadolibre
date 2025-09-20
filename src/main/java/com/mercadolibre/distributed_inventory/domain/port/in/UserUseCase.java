package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.UpdateUserRequestDTO;

import java.util.List;
import java.util.UUID;

public interface UserUseCase {
    User createUser(String username, String email, String password, Role.RoleName role, UUID storeId);
    User updateUserProfile(UUID userId, UpdateUserRequestDTO updateRequest);
    void changePassword(UUID userId, String currentPassword, String newPassword);
    User updateUser(UUID userId, UpdateUserRequestDTO updateRequest);
    User activateUser(UUID userId);
    User deactivateUser(UUID userId);
    User assignUserToStore(UUID userId, UUID storeId);
    void deleteUser(UUID userId);
    User getUserById(UUID userId);
    List<User> findUsersByStore(UUID storeId);
    List<User> findAllEmployees();
    List<User> findAllAdmins();
}
