package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class RoleTest {

    @Test
    public void shouldCreateValidRole() {
        UUID roleId = UUID.randomUUID();
        String description = "Administrator role";

        Role role = Role.builder()
                .id(roleId)
                .name(Role.RoleName.ADMIN)
                .description(description)
                .build();

        Assertions.assertThat(role.getId()).isEqualTo(roleId);
        Assertions.assertThat(role.getName()).isEqualTo(Role.RoleName.ADMIN);
        Assertions.assertThat(role.getDescription()).isEqualTo(description);
    }

    @Test
    public void shouldCreateEmployeeRole() {
        Role employeeRole = Role.builder()
                .name(Role.RoleName.EMPLOYEE)
                .description("Employee role")
                .build();

        Assertions.assertThat(employeeRole.getName()).isEqualTo(Role.RoleName.EMPLOYEE);
    }
}