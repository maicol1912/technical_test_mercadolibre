package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Perfil del usuario con información extendida")
public class UserProfileResponseDTO {

    @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174030")
    private UUID id;

    @Schema(description = "Nombre de usuario", example = "jdoe")
    private String username;

    @Schema(description = "Email del usuario", example = "jdoe@example.com")
    private String email;

    @Schema(description = "Nombre real del usuario", example = "John")
    private String firstName;

    @Schema(description = "Apellido real del usuario", example = "Doe")
    private String lastName;

    @Schema(description = "ID de la tienda asignada", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Nombre de la tienda asignada", example = "Sucursal Medellín")
    private String storeName;

    @Schema(description = "Rol del usuario", example = "OPERATOR")
    private String role;

    @Schema(description = "Último inicio de sesión", example = "2024-01-20T08:15:00")
    private LocalDateTime lastLoginAt;
}
