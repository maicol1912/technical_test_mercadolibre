package com.mercadolibre.distributed_inventory.integration.repository;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.RoleMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.UserMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.RoleRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.UserRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter.UserRepositoryAdapter;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserRepositoryIntegrationTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private UserRepository userJpaRepository;

    @Autowired
    private RoleRepository roleJpaRepository;

    private UserRepositoryAdapter userRepository;
    private UserMapper userMapper;
    private RoleMapper roleMapper;

    @BeforeEach
    void setUp() {
        roleMapper = new RoleMapper();
        userMapper = new UserMapper(roleMapper);
        userRepository = new UserRepositoryAdapter(userJpaRepository, userMapper);
    }

    @Test
    void shouldSaveAndFindUser() {
        RoleEntity roleEntity = RoleEntity.builder()
                .name(RoleEntity.RoleNameEntity.EMPLOYEE)
                .description("Employee role")
                .build();
        roleEntity = entityManager.persistAndFlush(roleEntity);

        Role role = roleMapper.toDomain(roleEntity);
        UUID storeId = UUID.randomUUID();

        User user = User.builder()
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .role(role)
                .storeId(storeId)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);
        Optional<User> found = userRepository.findById(saved.getId());

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getUsername()).isEqualTo("testuser");
        Assertions.assertThat(found.get().getEmail()).isEqualTo("test@example.com");
        Assertions.assertThat(found.get().getStoreId()).isEqualTo(storeId);
        Assertions.assertThat(found.get().isActive()).isTrue();
    }

    @Test
    void shouldFindByUsername() {
        RoleEntity roleEntity = RoleEntity.builder()
                .name(RoleEntity.RoleNameEntity.ADMIN)
                .description("Admin role")
                .build();
        roleEntity = entityManager.persistAndFlush(roleEntity);

        UserEntity entity = UserEntity.builder()
                .username("admin")
                .email("admin@example.com")
                .password("hashedPassword")
                .role(roleEntity)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(entity);

        Optional<User> found = userRepository.findByUsername("admin");

        Assertions.assertThat(found).isPresent();
        Assertions.assertThat(found.get().getEmail()).isEqualTo("admin@example.com");
        Assertions.assertThat(found.get().getRole().getName()).isEqualTo(Role.RoleName.ADMIN);
    }

    @Test
    void shouldCheckIfUsernameExists() {
        RoleEntity roleEntity = RoleEntity.builder()
                .name(RoleEntity.RoleNameEntity.EMPLOYEE)
                .description("Employee role")
                .build();
        roleEntity = entityManager.persistAndFlush(roleEntity);

        UserEntity entity = UserEntity.builder()
                .username("existinguser")
                .email("existing@example.com")
                .password("hashedPassword")
                .role(roleEntity)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(entity);

        boolean exists = userRepository.existsByUsername("existinguser");
        boolean notExists = userRepository.existsByUsername("nonexistentuser");

        Assertions.assertThat(exists).isTrue();
        Assertions.assertThat(notExists).isFalse();
    }

    @Test
    void shouldCheckIfEmailExists() {
        RoleEntity roleEntity = RoleEntity.builder()
                .name(RoleEntity.RoleNameEntity.EMPLOYEE)
                .description("Employee role")
                .build();
        roleEntity = entityManager.persistAndFlush(roleEntity);

        UserEntity entity = UserEntity.builder()
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .role(roleEntity)
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        entityManager.persistAndFlush(entity);

        boolean exists = userRepository.existsByEmail("test@example.com");
        boolean notExists = userRepository.existsByEmail("nonexistent@example.com");

        Assertions.assertThat(exists).isTrue();
        Assertions.assertThat(notExists).isFalse();
    }
}
