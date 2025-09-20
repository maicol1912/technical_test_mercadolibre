package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "Datos para cambiar la contraseña de un usuario")
public class ChangePasswordRequestDTO {

    @Schema(description = "Contraseña actual del usuario",
            example = "oldPassword123",
            required = true)
    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @Schema(description = "Nueva contraseña del usuario",
            example = "newPassword456",
            required = true)
    @NotBlank(message = "New password is required")
    @Size(min = 6, max = 100, message = "New password must be between 6 and 100 characters")
    private String newPassword;
}


