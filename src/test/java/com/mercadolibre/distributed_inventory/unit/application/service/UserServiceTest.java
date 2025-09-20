package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.UserService;
import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.out.RoleRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private RoleRepositoryPort roleRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldCreateUserSuccessfully() {
        UUID storeId = UUID.randomUUID();
        Role role = Role.builder()
                .id(UUID.randomUUID())
                .name(Role.RoleName.EMPLOYEE)
                .build();

        User savedUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .role(role)
                .storeId(storeId)
                .isActive(true)
                .build();

        Mockito.when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
        Mockito.when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(false);
        Mockito.when(roleRepository.findByName("EMPLOYEE")).thenReturn(Optional.of(role));
        Mockito.when(passwordEncoder.encode("password123")).thenReturn("encodedPassword");
        Mockito.when(userRepositoryPort.save(Mockito.any(User.class))).thenReturn(savedUser);

        User result = userService.createUser("testuser", "test@example.com",
                "password123", Role.RoleName.EMPLOYEE, storeId);

        Assertions.assertThat(result.getId()).isNotNull();
        Assertions.assertThat(result.getUsername()).isEqualTo("testuser");
        Assertions.assertThat(result.getEmail()).isEqualTo("test@example.com");
        Assertions.assertThat(result.getStoreId()).isEqualTo(storeId);
    }

    @Test
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        Mockito.when(userRepositoryPort.existsByUsername("existinguser")).thenReturn(true);

        Assertions.assertThatThrownBy(() ->
                        userService.createUser("existinguser", "test@example.com",
                                "password", Role.RoleName.EMPLOYEE, UUID.randomUUID()))
                .isInstanceOf(AlreadyExistsException.class);
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        Mockito.when(userRepositoryPort.existsByUsername("newuser")).thenReturn(false);
        Mockito.when(userRepositoryPort.existsByEmail("existing@example.com")).thenReturn(true);

        Assertions.assertThatThrownBy(() ->
                        userService.createUser("newuser", "existing@example.com",
                                "password", Role.RoleName.EMPLOYEE, UUID.randomUUID()))
                .isInstanceOf(AlreadyExistsException.class);
    }

    @Test
    void shouldThrowExceptionWhenEmployeeHasNoStore() {
        Mockito.when(userRepositoryPort.existsByUsername("testuser")).thenReturn(false);
        Mockito.when(userRepositoryPort.existsByEmail("test@example.com")).thenReturn(false);

        Assertions.assertThatThrownBy(() ->
                        userService.createUser("testuser", "test@example.com",
                                "password", Role.RoleName.EMPLOYEE, null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employees must be assigned to a store");
    }

    @Test
    void shouldGetUserById() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .username("testuser")
                .build();

        Mockito.when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));

        User result = userService.getUserById(userId);

        Assertions.assertThat(result.getId()).isEqualTo(userId);
        Assertions.assertThat(result.getUsername()).isEqualTo("testuser");
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        UUID userId = UUID.randomUUID();

        Mockito.when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        Assertions.assertThatThrownBy(() -> userService.getUserById(userId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void shouldDeactivateUser() {
        UUID userId = UUID.randomUUID();
        User user = User.builder()
                .id(userId)
                .isActive(true)
                .build();

        User deactivatedUser = User.builder()
                .id(userId)
                .isActive(false)
                .build();

        Mockito.when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        Mockito.when(userRepositoryPort.save(Mockito.any(User.class))).thenReturn(deactivatedUser);

        User result = userService.deactivateUser(userId);

        Assertions.assertThat(result.isActive()).isFalse();
    }
}
