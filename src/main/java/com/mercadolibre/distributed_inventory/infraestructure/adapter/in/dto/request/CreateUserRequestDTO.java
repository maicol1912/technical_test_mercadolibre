package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import com.mercadolibre.distributed_inventory.domain.model.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.UUID;

@Data
@Schema(description = "Datos para registrar un nuevo usuario en el sistema")
public class CreateUserRequestDTO {

    @Schema(description = "Nombre de usuario",
            example = "johndoe",
            required = true)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;

    @Schema(description = "Correo electrónico del usuario",
            example = "johndoe@email.com",
            required = true)
    @NotBlank(message = "Email is required")
    @Email(message = "Email format is invalid")
    private String email;

    @Schema(description = "Contraseña del usuario",
            example = "strongPassword123",
            required = true)
    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 100, message = "Password must be between 6 and 100 characters")
    private String password;

    @Schema(description = "Rol del usuario",
            example = "ADMIN",
            required = true)
    @NotNull(message = "Role is required")
    private Role.RoleName role;

    @Schema(description = "ID de la tienda asociada (opcional)",
            example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID storeId;

    @Schema(description = "Nombre del usuario", example = "John")
    private String firstName;

    @Schema(description = "Apellido del usuario", example = "Doe")
    private String lastName;
}
