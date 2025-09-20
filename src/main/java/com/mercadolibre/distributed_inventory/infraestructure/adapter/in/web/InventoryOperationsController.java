package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.AdjustStockRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.RestockRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.InventoryResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.InventoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/v1/inventory-operations")
@RequiredArgsConstructor
@Tag(name = "Inventory Operations", description = "Operaciones de ajuste y reposición de inventario")
@SecurityRequirement(name = "bearerAuth")
public class InventoryOperationsController {

    private final InventoryUseCase inventoryUseCase;
    private final InventoryMapper inventoryMapper;

    @PostMapping("/adjust-stock")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Ajustar stock",
            description = "Permite ajustar el stock de un producto en una tienda de forma manual. " +
                    "Este endpoint puede incrementar o decrementar la cantidad disponible."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock ajustado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o stock negativo resultante"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrados")
    })
    public ApiResponse<InventoryResponseDTO> adjustStock(@Valid @RequestBody AdjustStockRequestDTO request) {
        log.info("Adjusting stock for product {} at store {} by {}",
                request.getProductId(), request.getStoreId(), request.getQuantity());

        InventoryItem inventory = this.inventoryUseCase.adjustStock(
                request.getStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getActor(),
                request.getReferenceId()
        );

        return ApiResponse.success("Stock adjusted successfully",
                inventoryMapper.domainToResponse(inventory));
    }

    @PostMapping("/restock")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Reabastecer stock",
            description = "Permite ingresar nuevas unidades de un producto en el inventario de una tienda. " +
                    "Generalmente se utiliza al recibir mercancía."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock reabastecido exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrados")
    })
    public ApiResponse<InventoryResponseDTO> restock(@Valid @RequestBody RestockRequestDTO request) {
        log.info("Restocking {} units of product {} at store {}",
                request.getQuantity(), request.getProductId(), request.getStoreId());

        InventoryItem inventory = this.inventoryUseCase.restock(
                request.getStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getActor(),
                request.getReferenceId()
        );

        return ApiResponse.success("Restock completed successfully",
                inventoryMapper.domainToResponse(inventory));
    }

}
