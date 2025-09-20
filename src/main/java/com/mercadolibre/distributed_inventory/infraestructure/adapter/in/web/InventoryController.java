package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.model.*;
import com.mercadolibre.distributed_inventory.domain.port.in.InventoryUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.*;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.InventoryMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Tag(name = "Inventory Management", description = "Consultas de inventario y disponibilidad de stock por tienda")
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryUseCase inventoryUseCase;
    private final InventoryMapper inventoryMapper;

    @GetMapping("/availability")
    @Operation(
            summary = "Consultar disponibilidad de stock",
            description = "Obtiene la disponibilidad actual de un producto específico en una tienda. " +
                    "Incluye información de stock disponible, reservado, comprometido y en tránsito. " +
                    "Los resultados se cachean por 30 segundos para optimizar performance."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Disponibilidad consultada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Token JWT requerido"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos para acceder a esta tienda")
    })
    public ApiResponse<StockAvailabilityResponseDTO> getStockAvailability(
            @RequestParam UUID productId,
            @RequestParam UUID storeId,
            @RequestParam(defaultValue = "true") boolean useCache) {

        log.debug("Getting stock availability for product {} at store {}", productId, storeId);

        StockAvailability availability = this.inventoryUseCase.getStockAvailability(productId, storeId);

        return ApiResponse.success(inventoryMapper.stockAvailabilityToResponse(availability));
    }

    @GetMapping("/store/{storeId}")
    @Operation(
            summary = "Consultar inventario completo de tienda",
            description = "Obtiene la lista completa de productos con stock en una tienda específica. " +
                    "Incluye cantidades detalladas y estado de sincronización de cada item. " +
                    "Empleados solo pueden consultar su tienda asignada, admins tienen acceso completo."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Inventario consultado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos para acceder a esta tienda")
    })
    public ApiResponse<List<InventoryResponseDTO>> getInventoryByStore(@PathVariable UUID storeId) {
        log.debug("Getting inventory for store {}", storeId);

        List<InventoryItem> inventory = this.inventoryUseCase.listInventoryByStore(storeId);
        List<InventoryResponseDTO> response = inventory.stream()
                .map(inventoryMapper::domainToResponse)
                .toList();

        return ApiResponse.successList("Inventory retrieved successfully", response);
    }

    @GetMapping("/low-stock")
    @Operation(
            summary = "Consultar productos con stock bajo",
            description = "Obtiene la lista de productos que tienen stock por debajo del umbral especificado. " +
                    "Útil para alertas de reposición y gestión de compras. El umbral por defecto es 10 unidades."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Productos con stock bajo consultados exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos para acceder a esta tienda")
    })
    public ApiResponse<List<InventoryResponseDTO>> getLowStockItems(
            @RequestParam UUID storeId,
            @RequestParam(defaultValue = "10") int threshold) {

        log.debug("Getting low stock items for store {} with threshold {}", storeId, threshold);

        List<InventoryItem> lowStockItems = this.inventoryUseCase.listLowStockItems(storeId, threshold);
        List<InventoryResponseDTO> response = lowStockItems.stream()
                .map(inventoryMapper::domainToResponse)
                .toList();

        return ApiResponse.successList("Low stock items retrieved successfully", response);
    }
}