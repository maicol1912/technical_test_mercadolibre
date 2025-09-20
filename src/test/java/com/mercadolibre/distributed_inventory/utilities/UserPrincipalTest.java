package com.mercadolibre.distributed_inventory.utilities;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.security.UserPrincipal;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.UUID;

class UserPrincipalTest {

    private User testUser;
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setUp() {
        Role adminRole = Role.builder()
                .name(Role.RoleName.ADMIN)
                .description("Admin role")
                .build();

        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .role(adminRole)
                .storeId(UUID.randomUUID())
                .isActive(true)
                .build();

        userPrincipal = new UserPrincipal(testUser);
    }

    @Test
    void shouldReturnCorrectUserDetails() {
        Assertions.assertThat(userPrincipal.getUsername()).isEqualTo("testuser");
        Assertions.assertThat(userPrincipal.getPassword()).isEqualTo("hashedPassword");
        Assertions.assertThat(userPrincipal.getEmail()).isEqualTo("test@example.com");
        Assertions.assertThat(userPrincipal.getUserId()).isEqualTo(testUser.getId());
        Assertions.assertThat(userPrincipal.getStoreId()).isEqualTo(testUser.getStoreId());
    }

    @Test
    void shouldReturnCorrectAuthorities() {
        Collection<? extends GrantedAuthority> authorities = userPrincipal.getAuthorities();

        Assertions.assertThat(authorities).hasSize(1);
        Assertions.assertThat(authorities.iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void shouldReturnCorrectAccountStatus() {
        Assertions.assertThat(userPrincipal.isAccountNonExpired()).isTrue();
        Assertions.assertThat(userPrincipal.isAccountNonLocked()).isTrue();
        Assertions.assertThat(userPrincipal.isCredentialsNonExpired()).isTrue();
        Assertions.assertThat(userPrincipal.isEnabled()).isTrue();
    }

    @Test
    void shouldIdentifyAdminUser() {
        Assertions.assertThat(userPrincipal.isAdmin()).isTrue();
        Assertions.assertThat(userPrincipal.isEmployee()).isFalse();
    }

    @Test
    void shouldIdentifyEmployeeUser() {
        Role employeeRole = Role.builder()
                .name(Role.RoleName.EMPLOYEE)
                .build();

        User employeeUser = User.builder()
                .username("employee")
                .role(employeeRole)
                .storeId(UUID.randomUUID())
                .isActive(true)
                .build();

        UserPrincipal employeePrincipal = new UserPrincipal(employeeUser);

        Assertions.assertThat(employeePrincipal.isAdmin()).isFalse();
        Assertions.assertThat(employeePrincipal.isEmployee()).isTrue();
    }

    @Test
    void shouldCheckStoreAccess() {
        UUID userStoreId = testUser.getStoreId();
        UUID otherStoreId = UUID.randomUUID();

        Assertions.assertThat(userPrincipal.canAccessStore(userStoreId)).isTrue();
        Assertions.assertThat(userPrincipal.canAccessStore(otherStoreId)).isTrue();

        Role employeeRole = Role.builder()
                .name(Role.RoleName.EMPLOYEE)
                .build();

        User employeeUser = User.builder()
                .username("employee")
                .role(employeeRole)
                .storeId(userStoreId)
                .isActive(true)
                .build();

        UserPrincipal employeePrincipal = new UserPrincipal(employeeUser);

        Assertions.assertThat(employeePrincipal.canAccessStore(userStoreId)).isTrue();
        Assertions.assertThat(employeePrincipal.canAccessStore(otherStoreId)).isFalse();
    }

    @Test
    void shouldHandleInactiveUser() {
        User inactiveUser = User.builder()
                .username("inactive")
                .role(Role.builder().name(Role.RoleName.EMPLOYEE).build())
                .isActive(false)
                .build();

        UserPrincipal inactivePrincipal = new UserPrincipal(inactiveUser);

        Assertions.assertThat(inactivePrincipal.isEnabled()).isFalse();
    }
}

