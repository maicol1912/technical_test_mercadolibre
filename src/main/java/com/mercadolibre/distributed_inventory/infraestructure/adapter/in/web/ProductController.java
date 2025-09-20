package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.port.in.ProductUseCase;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.PageRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ProductRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.PageResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ProductResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.PageMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ProductMapper;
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
@RequestMapping("/api/products")
@AllArgsConstructor
@Tag(name = "Products", description = "Gestión del catálogo de productos")
@SecurityRequirement(name = "bearerAuth")
public class ProductController {

    private final ProductUseCase productUseCase;
    private final ProductMapper productMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear nuevo producto",
            description = "Crea un nuevo producto en el catálogo. " +
                    "Requiere una categoría existente y un SKU único en el sistema."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Producto creado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Categoría no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Ya existe un producto con ese SKU o nombre"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<ProductResponseDTO> createProduct(@Valid @RequestBody() ProductRequestDTO productDto) {
        return ApiResponse.success(
                this.productMapper.domainToResponse(this.productUseCase.createProduct(productMapper.dtoToDomain(productDto),productDto.getCategoryId()))
        );
    }

    @GetMapping
    @Operation(
            summary = "Listar productos",
            description = "Obtiene la lista paginada de todos los productos del catálogo " +
                    "con información de categoría y precios."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Productos obtenidos exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<PageResponseDTO<ProductResponseDTO>> getAllProducts(@ModelAttribute() @Valid PageRequestDTO pageRequestDto) {
        PageRequest pageRequest = PageMapper.toDomain(pageRequestDto);

        return ApiResponse.success(
                PageMapper.toDto(
                        productUseCase.listProducts(pageRequest),
                        productMapper::domainToResponse
                )
        );
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Obtener producto por ID",
            description = "Obtiene los detalles completos de un producto específico " +
                    "incluyendo información de categoría y precios actuales."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido")
    })
    public ApiResponse<ProductResponseDTO> getProductById(@PathVariable UUID id) {
        return ApiResponse.success(
                this.productMapper.domainToResponse(this.productUseCase.getProduct(id))
        );
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Actualizar producto",
            description = "Actualiza la información de un producto existente. " +
                    "Se puede cambiar nombre, descripción, categoría y precio."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Producto actualizado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o categoría no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "SKU ya existe en otro producto"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<ProductResponseDTO> updateProduct(@PathVariable UUID id,@Valid @RequestBody ProductRequestDTO productRequestDTO) {
        return ApiResponse.success(
                this.productMapper.domainToResponse(
                        this.productUseCase.updateProduct(id,this.productMapper.dtoToDomain(productRequestDTO))
                )
        );
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Eliminar producto",
            description = "Elimina un producto del catálogo. " +
                    "No se puede eliminar si tiene movimientos de inventario asociados."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Producto eliminado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "No se puede eliminar, tiene movimientos asociados"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos de administrador")
    })
    public ApiResponse<UUID> deleteProduct(@PathVariable UUID id) {
        this.productUseCase.deleteProduct(id);
        return ApiResponse.success(
                null
        );
    }
}