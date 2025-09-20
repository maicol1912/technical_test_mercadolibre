package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.port.in.StoreUseCase;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.PageRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.StoreRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.PageResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.StoreResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.PageMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.StoreMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/stores")
@AllArgsConstructor
@Tag(name = "Stores", description = "Gestión de tiendas y sucursales")
@SecurityRequirement(name = "bearerAuth")
public class StoreController {

    private final StoreUseCase storeUseCase;
    private final StoreMapper storeMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear nueva tienda",
            description = "Crea una nueva tienda en el sistema. " +
                    "El código de tienda debe ser único y será usado para identificación interna."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Tienda creada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe una tienda con ese código"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<StoreResponseDTO> createStore(@Valid @RequestBody() StoreRequestDTO storeRequestDTO) {
        return ApiResponse.success(
                this.storeMapper.domainToResponse(this.storeUseCase.createStore(storeMapper.dtoToDomain(storeRequestDTO)))
        );
    }

    @GetMapping
    @Operation(
            summary = "Listar tiendas",
            description = "Obtiene la lista paginada de todas las tiendas del sistema " +
                    "con información de ubicación y códigos identificadores."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tiendas obtenidas exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<PageResponseDTO<StoreResponseDTO>> getAllStores(@ModelAttribute() @Valid PageRequestDTO pageRequestDto) {
        PageRequest pageRequest = PageMapper.toDomain(pageRequestDto);

        return ApiResponse.success(
                PageMapper.toDto(
                        storeUseCase.listStores(pageRequest),
                        storeMapper::domainToResponse
                )
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener tienda por ID",
            description = "Obtiene los detalles completos de una tienda específica " +
                    "incluyendo código, nombre y dirección física."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tienda encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<StoreResponseDTO> getStoreById(@PathVariable UUID id) {
        return ApiResponse.success(
                this.storeMapper.domainToResponse(this.storeUseCase.getStore(id))
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar tienda",
            description = "Actualiza la información de una tienda existente. " +
                    "Se puede cambiar código, nombre y dirección."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tienda actualizada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Código de tienda ya existe"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<StoreResponseDTO> updateStore(@PathVariable UUID id,@Valid @RequestBody StoreRequestDTO storeRequestDTO) {
        return ApiResponse.success(
                this.storeMapper.domainToResponse(
                        this.storeUseCase.updateStore(id,this.storeMapper.dtoToDomain(storeRequestDTO))
                )
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar tienda",
            description = "Elimina una tienda del sistema. " +
                    "No se puede eliminar si tiene inventario o usuarios asignados."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Tienda eliminada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "No se puede eliminar, tiene datos asociados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<UUID> deleteStore(@PathVariable UUID id) {
        this.storeUseCase.deleteStore(id);
        return ApiResponse.success(
                null
        );
    }
}
