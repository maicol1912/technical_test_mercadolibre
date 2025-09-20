package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
@Schema(description = "Respuesta de autenticación con tokens JWT")
public class LoginResponseDTO {

    @Schema(description = "Token de acceso JWT", example = "eyJhbGciOiJIUzUxMiJ9...")
    private String accessToken;

    @Schema(description = "Token de renovación", example = "eyJhbGciOiJIUzUxMiJ9...")
    private String refreshToken;

    @Schema(description = "Tipo de token", example = "Bearer")
    private String tokenType;

    @Schema(description = "Tiempo de vida del token en segundos", example = "3600")
    private int expiresIn;

    @Schema(description = "ID único del usuario", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID userId;

    @Schema(description = "Nombre de usuario", example = "admin")
    private String username;

    @Schema(description = "Email del usuario", example = "admin@admin.com")
    private String email;

    @Schema(description = "ID de la tienda asignada (null para admins)",
            example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Rol del usuario", example = "ADMIN")
    private String role;
}
