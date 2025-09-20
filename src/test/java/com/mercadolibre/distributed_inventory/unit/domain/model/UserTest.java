package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class UserTest {

    @Test
    public void shouldCreateValidUser() {
        UUID userId = UUID.randomUUID();
        UUID storeId = UUID.randomUUID();
        Role adminRole = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User user = User.builder()
                .id(userId)
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .role(adminRole)
                .storeId(storeId)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Assertions.assertThat(user.getId()).isEqualTo(userId);
        Assertions.assertThat(user.getUsername()).isEqualTo("testuser");
        Assertions.assertThat(user.getEmail()).isEqualTo("test@example.com");
        Assertions.assertThat(user.getStoreId()).isEqualTo(storeId);
        Assertions.assertThat(user.isActive()).isTrue();
    }

    @Test
    public void shouldIdentifyAdminUser() {
        Role adminRole = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User adminUser = User.builder()
                .role(adminRole)
                .build();

        Assertions.assertThat(adminUser.isAdmin()).isTrue();
        Assertions.assertThat(adminUser.isEmployee()).isFalse();
    }

    @Test
    public void shouldIdentifyEmployeeUser() {
        Role employeeRole = Role.builder()
                .name(Role.RoleName.EMPLOYEE)
                .build();

        User employeeUser = User.builder()
                .role(employeeRole)
                .build();

        Assertions.assertThat(employeeUser.isAdmin()).isFalse();
        Assertions.assertThat(employeeUser.isEmployee()).isTrue();
    }

    @Test
    public void adminShouldAccessAnyStore() {
        UUID storeId = UUID.randomUUID();
        Role adminRole = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User adminUser = User.builder()
                .role(adminRole)
                .build();

        Assertions.assertThat(adminUser.canAccessStore(storeId)).isTrue();
    }

    @Test
    public void employeeShouldOnlyAccessAssignedStore() {
        UUID assignedStoreId = UUID.randomUUID();
        UUID otherStoreId = UUID.randomUUID();
        Role employeeRole = Role.builder()
                .name(Role.RoleName.EMPLOYEE)
                .build();

        User employeeUser = User.builder()
                .role(employeeRole)
                .storeId(assignedStoreId)
                .build();

        Assertions.assertThat(employeeUser.canAccessStore(assignedStoreId)).isTrue();
        Assertions.assertThat(employeeUser.canAccessStore(otherStoreId)).isFalse();
    }
}
