package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.port.in.CategoryUseCase;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CategoryRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.CategoryResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.PageResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.CategoryMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.PageRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.PageMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Tag(name = "Categories", description = "Gestión de categorías de productos del catálogo")
@SecurityRequirement(name = "bearerAuth")
public class CategoryController {

    private final CategoryUseCase categoryUseCase;
    private final CategoryMapper categoryMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear nueva categoría",
            description = "Crea una nueva categoría de productos. " +
                    "El nombre debe ser único en el sistema y será usado para organizar los productos."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Categoría creada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe una categoría con ese nombre"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<CategoryResponseDTO> createCategory(@Valid @RequestBody() CategoryRequestDTO categoryDto) {
        return ApiResponse.success(
                categoryMapper.domainToResponse(this.categoryUseCase.createCategory(categoryMapper.dtoToDomain(categoryDto)))
        );
    }

    @GetMapping
    @Operation(
            summary = "Listar categorías",
            description = "Obtiene la lista paginada de todas las categorías disponibles. " +
                    "Permite configurar el tamaño de página y ordenamiento."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Categorías obtenidas exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<PageResponseDTO<CategoryResponseDTO>> getAllCategories(@ModelAttribute() @Valid PageRequestDTO pageRequestDto) {
        PageRequest pageRequest = PageMapper.toDomain(pageRequestDto);

        return ApiResponse.success(
                PageMapper.toDto(
                        categoryUseCase.listCategories(pageRequest),
                        categoryMapper::domainToResponse
                )
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener categoría por ID",
            description = "Obtiene los detalles completos de una categoría específica usando su ID único."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Categoría encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<CategoryResponseDTO> getCategoryById(@PathVariable UUID id) {
        return ApiResponse.success(
                this.categoryMapper.domainToResponse(this.categoryUseCase.getCategory(id))
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar categoría",
            description = "Actualiza la información de una categoría existente. " +
                    "Solo se pueden modificar el nombre y descripción."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Categoría actualizada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe otra categoría con ese nombre"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<CategoryResponseDTO> updateCategory(@PathVariable UUID id,@Valid @RequestBody CategoryRequestDTO categoryRequestDTO) {
        return ApiResponse.success(
                this.categoryMapper.domainToResponse(
                        this.categoryUseCase.updateCategory(id,this.categoryMapper.dtoToDomain(categoryRequestDTO))
                )
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar categoría",
            description = "Elimina una categoría del sistema. " +
                    "No se puede eliminar si tiene productos asociados."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Categoría eliminada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "No se puede eliminar, tiene productos asociados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<UUID> deleteCategory(@PathVariable UUID id) {
        this.categoryUseCase.deleteCategory(id);
        return ApiResponse.success(
                null
        );
    }
}
