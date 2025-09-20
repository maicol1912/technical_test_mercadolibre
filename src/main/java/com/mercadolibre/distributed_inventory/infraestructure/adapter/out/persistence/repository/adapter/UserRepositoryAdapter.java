package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.domain.port.out.UserRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.UserMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserRepository userJpaRepository;
    private final UserMapper userEntityMapper;

    @Override
    public Optional<User> findByUsername(String username) {
        log.debug("Finding user by username: {}", username);

        Optional<UserEntity> user = userJpaRepository.findByUsername(username);
        return user.map(userEntityMapper::entityToDomain);
    }

    @Override
    public Optional<User> findById(UUID id) {
        log.debug("Finding user by id: {}", id);

        return userJpaRepository.findById(id)
                .map(userEntityMapper::entityToDomain);
    }

    @Override
    public User save(User user) {
        log.debug("Saving user: {}", user.getUsername());

        try {
            UserEntity userEntity = userEntityMapper.domainToEntity(user);
            UserEntity savedEntity = userJpaRepository.save(userEntity);

            log.info("User saved successfully: {}", user.getUsername());
            return userEntityMapper.entityToDomain(savedEntity);

        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation when saving user {}: {}", user.getUsername(), e.getMessage());
            throw new com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException(
                    "user", "Username or email already exists");
        } catch (Exception e) {
            log.error("Error saving user {}: {}", user.getUsername(), e.getMessage(), e);
            throw new RuntimeException("Failed to save user", e);
        }
    }

    @Override
    public void delete(UUID id) {
        log.debug("Deleting user with id: {}", id);

        try {
            if (!userJpaRepository.existsById(id)) {
                log.warn("Attempted to delete non-existent user: {}", id);
                throw new com.mercadolibre.distributed_inventory.domain.exception.NotFoundException(
                        "user", id.toString());
            }

            userJpaRepository.deleteById(id);
            log.info("User deleted successfully: {}", id);

        } catch (Exception e) {
            log.error("Error deleting user {}: {}", id, e.getMessage(), e);
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    @Override
    public boolean existsByUsername(String username) {
        log.debug("Checking if username exists: {}", username);

        boolean exists = userJpaRepository.existsByUsername(username);
        log.debug("Username {} exists: {}", username, exists);

        return exists;
    }

    @Override
    public boolean existsByEmail(String email) {
        log.debug("Checking if email exists: {}", email);

        boolean exists = userJpaRepository.existsByEmail(email);
        log.debug("Email {} exists: {}", email, exists);

        return exists;
    }

    @Override
    public List<User> findActiveUsersByRole(String role) {
        return userJpaRepository.findActiveUsersByRole(RoleEntity.RoleNameEntity.valueOf(role))
                .stream().map(userEntityMapper::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<User> findActiveUsersByStoreId(UUID storeId) {
        return userJpaRepository.findActiveUsersByStoreId(storeId)
                .stream().map(userEntityMapper::entityToDomain)
                .collect(Collectors.toList());
    }
}
