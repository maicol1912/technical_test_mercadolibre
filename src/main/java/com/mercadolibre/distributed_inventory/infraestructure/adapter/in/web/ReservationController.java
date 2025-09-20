package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.port.in.ReservationUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ConfirmSaleRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ReleaseStockRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.ReserveStockRequestDTO;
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
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Stock Reservations", description = "Gestión de reservas de stock para órdenes")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final ReservationUseCase reservationUseCase;
    private final InventoryMapper inventoryMapper;

    @PostMapping("/reserve-stock")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Reservar stock",
            description = "Permite reservar unidades de un producto en una tienda para una orden específica."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Stock reservado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o stock insuficiente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrados")
    })
    public ApiResponse<InventoryResponseDTO> reserveStock(@Valid @RequestBody ReserveStockRequestDTO request) {
        log.info("Reserving {} units of product {} at store {} for order {}",
                request.getQuantity(), request.getProductId(), request.getStoreId(), request.getOrderRef());

        InventoryItem inventory = this.reservationUseCase.reserveStock(
                request.getStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getOrderRef()
        );

        return ApiResponse.success("Stock reserved successfully",
                inventoryMapper.domainToResponse(inventory));
    }

    @PostMapping("/release-stock")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Liberar stock reservado",
            description = "Permite liberar unidades previamente reservadas de un producto en una tienda."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Stock liberado exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o reserva inexistente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrados")
    })
    public ApiResponse<InventoryResponseDTO> releaseStock(@Valid @RequestBody ReleaseStockRequestDTO request) {
        log.info("Releasing {} units of product {} at store {} for order {}",
                request.getQuantity(), request.getProductId(), request.getStoreId(), request.getOrderRef());

        InventoryItem inventory = this.reservationUseCase.releaseStock(
                request.getStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getOrderRef()
        );

        return ApiResponse.success("Stock released successfully",
                inventoryMapper.domainToResponse(inventory));
    }

    @PostMapping("/confirm-stock")
    @ResponseStatus(HttpStatus.OK)
    @Operation(
            summary = "Confirmar venta",
            description = "Confirma la venta y descuenta definitivamente el stock reservado para una orden."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Venta confirmada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos o reserva inexistente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Producto o tienda no encontrados")
    })
    public ApiResponse<InventoryResponseDTO> confirmSale(@Valid @RequestBody ConfirmSaleRequestDTO request) {
        log.info("Confirming sale of {} units for product {} at store {} for order {}",
                request.getQuantity(), request.getProductId(), request.getStoreId(), request.getOrderRef());

        InventoryItem inventory = this.reservationUseCase.confirmSale(
                request.getStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getOrderRef()
        );

        return ApiResponse.success("Sale confirmed successfully",
                inventoryMapper.domainToResponse(inventory));
    }
}