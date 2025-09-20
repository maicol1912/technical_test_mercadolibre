package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.in.UserUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.RoleRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.UpdateUserRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService implements UserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(String username, String email, String password, Role.RoleName roleName, UUID storeId) {
        log.info("Creating user: {} with role: {}", username, roleName);

        if (userRepositoryPort.existsByUsername(username)) {
            throw new AlreadyExistsException("user", "Username already exists: " + username);
        }

        if (userRepositoryPort.existsByEmail(email)) {
            throw new AlreadyExistsException("user", "Email already exists: " + email);
        }

        if (roleName == Role.RoleName.EMPLOYEE && storeId == null) {
            throw new IllegalArgumentException("Employees must be assigned to a store");
        }

        if (roleName == Role.RoleName.ADMIN && storeId != null) {
            log.warn("Admins should not be assigned to specific stores. StoreId will be ignored.");
            storeId = null;
        }

        Role role = roleRepository.findByName(
                        roleName.toString())
                .orElseThrow(() -> new NotFoundException("role", roleName.name()));

        User user = User.builder()
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(password))
                .storeId(storeId)
                .isActive(true)
                .role(role)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User savedUser = userRepositoryPort.save(user);

        log.info("User created successfully: {} with ID: {}", username, savedUser.getId());
        return savedUser;
    }

    @Override
    @Transactional
    public User updateUserProfile(UUID userId, UpdateUserRequestDTO updateRequest) {
        log.info("Updating profile for user: {}", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        boolean hasChanges = false;

        if (updateRequest.getEmail() != null && !updateRequest.getEmail().equals(user.getEmail())) {
            if (userRepositoryPort.existsByEmail(updateRequest.getEmail())) {
                throw new AlreadyExistsException("user", "Email already exists");
            }
            user.setEmail(updateRequest.getEmail());
            hasChanges = true;
        }

        if (hasChanges) {
            user.setUpdatedAt(LocalDateTime.now());
            user = userRepositoryPort.save(user);
        }

        return user;
    }

    @Override
    @Transactional
    public void changePassword(UUID userId, String currentPassword, String newPassword) {
        log.info("Changing password for user: {}", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepositoryPort.save(user);

        log.info("Password changed successfully for user: {}", userId);
    }

    @Override
    @Transactional
    public User updateUser(UUID userId, UpdateUserRequestDTO updateRequest) {
        log.info("Updating user: {} with admin privileges", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        boolean hasChanges = false;

        if (updateRequest.getEmail() != null && !updateRequest.getEmail().equals(user.getEmail())) {
            if (userRepositoryPort.existsByEmail(updateRequest.getEmail())) {
                throw new AlreadyExistsException("user", "Email already exists");
            }
            user.setEmail(updateRequest.getEmail());
            hasChanges = true;
        }

        if (hasChanges) {
            user.setUpdatedAt(LocalDateTime.now());
            return userRepositoryPort.save(user);
        }

        return user;
    }

    @Override
    @Transactional
    public User deactivateUser(UUID userId) {
        log.info("Deactivating user: {}", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));


        user.setActive(false);
        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public User activateUser(UUID userId) {
        log.info("Activating user: {}", userId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        if (user.isActive()) {
            return user;
        }

        User activatedUser = User.builder()
                .isActive(true)
                .updatedAt(LocalDateTime.now())
                .build();

        return userRepositoryPort.save(activatedUser);
    }

    @Override
    @Transactional
    public User assignUserToStore(UUID userId, UUID storeId) {
        log.info("Assigning user {} to store {}", userId, storeId);

        User user = userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        if (user.isAdmin()) {
            throw new IllegalArgumentException("Admins cannot be assigned to specific stores");
        }

        user.setStoreId(storeId);
        return userRepositoryPort.save(user);
    }

    @Override
    @Transactional
    public void deleteUser(UUID userId) {
        log.info("Deleting user: {}", userId);

        userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));

        userRepositoryPort.delete(userId);
        log.info("User deleted successfully: {}", userId);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(UUID userId) {
        log.debug("Getting user by id: {}", userId);

        return userRepositoryPort.findById(userId)
                .orElseThrow(() -> new NotFoundException("user", userId.toString()));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findUsersByStore(UUID storeId) {
        log.debug("Finding users for store: {}", storeId);

        return userRepository.findActiveUsersByStoreId(storeId)
                .stream()
                .map(userEntity -> userRepositoryPort.findById(userEntity.getId()).orElse(null))
                .filter(user -> user != null)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllEmployees() {
        log.debug("Finding all employees");

        return userRepository.findActiveUsersByRole(RoleEntity.RoleNameEntity.EMPLOYEE.toString())
                .stream()
                .map(userEntity -> userRepositoryPort.findById(userEntity.getId()).orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAllAdmins() {
        log.debug("Finding all admins");

        return userRepository.findActiveUsersByRole(RoleEntity.RoleNameEntity.ADMIN.toString())
                .stream()
                .map(userEntity -> userRepositoryPort.findById(userEntity.getId()).orElse(null))
                .filter(Objects::nonNull)
                .toList();
    }
}
