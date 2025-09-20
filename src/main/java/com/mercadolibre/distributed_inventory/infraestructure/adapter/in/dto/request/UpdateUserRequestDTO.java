package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
@Schema(description = "Datos para actualizar información de un usuario")
public class UpdateUserRequestDTO {

    @Schema(description = "Correo electrónico del usuario",
            example = "johndoe@email.com")
    @Email(message = "Email format is invalid")
    private String email;

    @Schema(description = "Nombre del usuario", example = "John")
    private String firstName;

    @Schema(description = "Apellido del usuario", example = "Doe")
    private String lastName;

    @Schema(description = "Estado de activación del usuario",
            example = "true")
    private Boolean active;
}

