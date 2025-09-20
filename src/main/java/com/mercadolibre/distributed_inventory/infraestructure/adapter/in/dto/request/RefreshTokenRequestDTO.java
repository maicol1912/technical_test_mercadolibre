package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "Datos para refrescar un token JWT")
public class RefreshTokenRequestDTO {

    @Schema(description = "Token de refresco emitido previamente",
            example = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
            required = true)
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}

