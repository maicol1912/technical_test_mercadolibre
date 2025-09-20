package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import com.mercadolibre.distributed_inventory.domain.model.User;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CreateUserRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.UserProfileResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.UserResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.RoleEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.UserEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@AllArgsConstructor
public class UserMapper {
    private final RoleMapper roleMapper;

    public User dtoToDomain(CreateUserRequestDTO dto) {
        if (dto == null) {
            return null;
        }

        return User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(dto.getPassword())
                .storeId(dto.getStoreId())
                .isActive(true)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public User entityToDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }

        return User.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .email(entity.getEmail())
                .isActive(entity.getIsActive())
                .password(entity.getPassword())
                .storeId(entity.getStoreId())
                .role(roleMapper.toDomain(entity.getRole()))
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .lastLoginAt(entity.getLastLoginAt())
                .build();
    }

    public UserEntity domainToEntity(User domain) {
        if (domain == null) {
            return null;
        }

        return UserEntity.builder()
                .id(domain.getId())
                .username(domain.getUsername())
                .email(domain.getEmail())
                .password(domain.getPassword())
                .isActive(domain.isActive())
                .storeId(domain.getStoreId())
                .role(roleMapper.toEntity(domain.getRole()))
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .lastLoginAt(domain.getLastLoginAt())
                .build();
    }

    public UserResponseDTO domainToResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .storeId(user.getStoreId())
                .active(user.isActive())
                .role(user.getRole().getName().toString())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    public UserProfileResponseDTO domainToProfileResponse(User user) {
        if (user == null) {
            return null;
        }

        return UserProfileResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .storeId(user.getStoreId())
                .role(user.getRole().getName().toString())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    private Set<Role> mapRolesToDomain(Set<RoleEntity> roleEntities) {
        if (roleEntities == null) {
            return Set.of();
        }

        return roleEntities.stream()
                .map(this::roleEntityToDomain)
                .collect(Collectors.toSet());
    }

    private Set<RoleEntity> mapRolesToEntity(Set<Role> roles) {
        if (roles == null) {
            return Set.of();
        }

        return roles.stream()
                .map(this::roledomainToEntity)
                .collect(Collectors.toSet());
    }

    private Role roleEntityToDomain(RoleEntity entity) {
        return Role.builder()
                .id(entity.getId())
                .name(mapRoleNameToDomain(entity.getName()))
                .description(entity.getDescription())
                .build();
    }

    private RoleEntity roledomainToEntity(Role domain) {
        return RoleEntity.builder()
                .id(domain.getId())
                .name(mapRoleNameToEntity(domain.getName()))
                .description(domain.getDescription())
                .build();
    }

    private Role.RoleName mapRoleNameToDomain(RoleEntity.RoleNameEntity entity) {
        return switch (entity) {
            case ADMIN -> Role.RoleName.ADMIN;
            case EMPLOYEE -> Role.RoleName.EMPLOYEE;
        };
    }

    private RoleEntity.RoleNameEntity mapRoleNameToEntity(Role.RoleName domain) {
        return switch (domain) {
            case ADMIN -> RoleEntity.RoleNameEntity.ADMIN;
            case EMPLOYEE -> RoleEntity.RoleNameEntity.EMPLOYEE;
        };
    }
}
