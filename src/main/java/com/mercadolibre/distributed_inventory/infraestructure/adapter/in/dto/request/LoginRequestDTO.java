package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.Getter;

@Data
@Schema(description = "Datos para autenticación de usuario")
@Getter
public class LoginRequestDTO {

    @Schema(description = "Nombre de usuario", example = "admin", required = true)
    @NotBlank(message = "Username is required")
    private String username;

    @Schema(description = "Contraseña del usuario", example = "admin", required = true)
    @NotBlank(message = "Password is required")
    private String password;
}
