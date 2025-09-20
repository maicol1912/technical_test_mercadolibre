package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Información básica del usuario")
public class UserResponseDTO {

    @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174030")
    private UUID id;

    @Schema(description = "Nombre de usuario", example = "admin")
    private String username;

    @Schema(description = "Email del usuario", example = "admin@admin.com")
    private String email;

    @Schema(description = "Nombre real del usuario", example = "Michael")
    private String firstName;

    @Schema(description = "Apellido real del usuario", example = "Garcila")
    private String lastName;

    @Schema(description = "ID de la tienda asignada", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Nombre de la tienda asignada", example = "Sucursal Bogotá")
    private String storeName;

    @Schema(description = "Rol del usuario", example = "ADMIN")
    private String role;

    @Schema(description = "Estado activo del usuario", example = "true")
    private boolean active;

    @Schema(description = "Fecha de creación", example = "2024-01-10T14:30:00")
    private LocalDateTime createdAt;

    @Schema(description = "Fecha de última actualización", example = "2024-01-18T09:00:00")
    private LocalDateTime updatedAt;

    @Schema(description = "Último inicio de sesión", example = "2024-01-20T08:15:00")
    private LocalDateTime lastLoginAt;
}
