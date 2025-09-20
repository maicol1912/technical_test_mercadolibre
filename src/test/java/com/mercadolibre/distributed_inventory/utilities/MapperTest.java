package com.mercadolibre.distributed_inventory.utilities;

import com.mercadolibre.distributed_inventory.domain.model.Category;
import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CategoryRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.StoreRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.CategoryResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.StoreResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.UserResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.RoleMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.StoreMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.UserMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

class MapperTest {

    private CategoryMapper categoryMapper;
    private StoreMapper storeMapper;
    private RoleMapper roleMapper;
    private UserMapper userMapper;

    @BeforeEach
    void setUp() {
        categoryMapper = new CategoryMapper();
        storeMapper = new StoreMapper();
        roleMapper = new RoleMapper();
        userMapper = new UserMapper(roleMapper);
    }

    @Test
    void shouldMapCategoryDtoToDomain() {
        CategoryRequestDTO dto = new CategoryRequestDTO();
        dto.setName("Electronics");
        dto.setDescription("Electronic devices");

        Category category = categoryMapper.dtoToDomain(dto);

        Assertions.assertThat(category.getName()).isEqualTo("Electronics");
        Assertions.assertThat(category.getDescription()).isEqualTo("Electronic devices");
    }

    @Test
    void shouldMapCategoryDomainToResponse() {
        Category category = Category.builder()
                .id(UUID.randomUUID())
                .name("Electronics")
                .description("Electronic devices")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        CategoryResponseDTO response = categoryMapper.domainToResponse(category);

        Assertions.assertThat(response.getId()).isEqualTo(category.getId());
        Assertions.assertThat(response.getName()).isEqualTo("Electronics");
        Assertions.assertThat(response.getDescription()).isEqualTo("Electronic devices");
    }

    @Test
    void shouldMapCategoryEntityToDomain() {
        CategoryEntity entity = CategoryEntity.builder()
                .id(UUID.randomUUID())
                .name("Books")
                .description("Book collection")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Category category = categoryMapper.entityToDomain(entity);

        Assertions.assertThat(category.getId()).isEqualTo(entity.getId());
        Assertions.assertThat(category.getName()).isEqualTo("Books");
        Assertions.assertThat(category.getDescription()).isEqualTo("Book collection");
    }

    @Test
    void shouldMapStoreDtoToDomain() {
        StoreRequestDTO dto = new StoreRequestDTO();
        dto.setCode("ST-001");
        dto.setName("Main Store");
        dto.setAddress("123 Main St");

        Store store = storeMapper.dtoToDomain(dto);

        Assertions.assertThat(store.getCode()).isEqualTo("ST-001");
        Assertions.assertThat(store.getName()).isEqualTo("Main Store");
        Assertions.assertThat(store.getAddress()).isEqualTo("123 Main St");
    }

    @Test
    void shouldMapStoreDomainToResponse() {
        Store store = Store.builder()
                .id(UUID.randomUUID())
                .code("ST-001")
                .name("Main Store")
                .address("123 Main St")
                .build();

        StoreResponseDTO response = storeMapper.domainToResponse(store);

        Assertions.assertThat(response.getId()).isEqualTo(store.getId());
        Assertions.assertThat(response.getCode()).isEqualTo("ST-001");
        Assertions.assertThat(response.getName()).isEqualTo("Main Store");
        Assertions.assertThat(response.getAddress()).isEqualTo("123 Main St");
    }

    @Test
    void shouldMapRoleEntityToDomain() {
        RoleEntity entity = RoleEntity.builder()
                .id(UUID.randomUUID())
                .name(RoleEntity.RoleNameEntity.ADMIN)
                .description("Administrator role")
                .build();

        Role role = roleMapper.toDomain(entity);

        Assertions.assertThat(role.getId()).isEqualTo(entity.getId());
        Assertions.assertThat(role.getName()).isEqualTo(Role.RoleName.ADMIN);
        Assertions.assertThat(role.getDescription()).isEqualTo("Administrator role");
    }

    @Test
    void shouldMapUserEntityToDomain() {
        RoleEntity roleEntity = RoleEntity.builder()
                .name(RoleEntity.RoleNameEntity.EMPLOYEE)
                .description("Employee role")
                .build();

        UserEntity entity = UserEntity.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .password("hashedPassword")
                .role(roleEntity)
                .storeId(UUID.randomUUID())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        User user = userMapper.entityToDomain(entity);

        Assertions.assertThat(user.getId()).isEqualTo(entity.getId());
        Assertions.assertThat(user.getUsername()).isEqualTo("testuser");
        Assertions.assertThat(user.getEmail()).isEqualTo("test@example.com");
        Assertions.assertThat(user.getRole().getName()).isEqualTo(Role.RoleName.EMPLOYEE);
        Assertions.assertThat(user.isActive()).isTrue();
    }

    @Test
    void shouldMapUserDomainToResponse() {
        Role role = Role.builder()
                .name(Role.RoleName.ADMIN)
                .build();

        User user = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .email("admin@example.com")
                .role(role)
                .storeId(UUID.randomUUID())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .lastLoginAt(LocalDateTime.now())
                .build();

        UserResponseDTO response = userMapper.domainToResponse(user);

        Assertions.assertThat(response.getId()).isEqualTo(user.getId());
        Assertions.assertThat(response.getUsername()).isEqualTo("admin");
        Assertions.assertThat(response.getEmail()).isEqualTo("admin@example.com");
        Assertions.assertThat(response.getRole()).isEqualTo("ADMIN");
        Assertions.assertThat(response.isActive()).isTrue();
    }
}