package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.web;

import com.mercadolibre.distributed_inventory.domain.model.Transfer;
import com.mercadolibre.distributed_inventory.domain.port.in.TransferUseCase;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.CreateTransferRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.ApiResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.TransferResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.TransferMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/transfers")
@RequiredArgsConstructor
@Tag(name = "Store Transfers", description = "Gestión de transferencias de productos entre tiendas")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    private final TransferUseCase transferUseCase;
    private final TransferMapper transferMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear transferencia",
            description = "Crea una nueva transferencia de productos entre tiendas. " +
                    "Valida que haya suficiente stock disponible en la tienda origen antes de crear la transferencia. " +
                    "El estado inicial será PENDING hasta que se inicie el proceso."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Transferencia creada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos de entrada inválidos"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda o producto no encontrado"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Stock insuficiente en tienda origen")
    })
    public ApiResponse<TransferResponseDTO> createTransfer(@Valid @RequestBody CreateTransferRequestDTO request) {
        log.info("Creating transfer from store {} to store {} for product {}",
                request.getFromStoreId(), request.getToStoreId(), request.getProductId());

        Transfer transfer = transferUseCase.createTransfer(
                request.getFromStoreId(),
                request.getToStoreId(),
                request.getProductId(),
                request.getQuantity(),
                request.getRequestedBy()
        );

        return ApiResponse.success("Transfer created successfully",
                transferMapper.domainToResponse(transfer));
    }

    @GetMapping
    @Operation(
            summary = "Consultar transferencias",
            description = "Obtiene lista de transferencias con filtros opcionales. " +
                    "Permite filtrar por tienda (origen o destino), producto específico o estado de transferencia. " +
                    "Si no se aplican filtros, retorna todas las transferencias."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transferencias consultadas exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Tienda o producto no encontrado")
    })
    public ApiResponse<List<TransferResponseDTO>> getAllTransfers(
            @RequestParam(required = false) UUID storeId,
            @RequestParam(required = false) UUID productId,
            @RequestParam(required = false) Transfer.Status status) {

        List<Transfer> transfers = transferUseCase.getAllTransfers(storeId, productId, status);
        List<TransferResponseDTO> response = transfers.stream()
                .map(transferMapper::domainToResponse)
                .toList();

        return ApiResponse.success("Transfers retrieved successfully", response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Consultar transferencia por ID",
            description = "Obtiene los detalles completos de una transferencia específica incluyendo " +
                    "información de tiendas, producto, cantidades y estado actual."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transferencia encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transferencia no encontrada")
    })
    public ApiResponse<TransferResponseDTO> getTransferById(@PathVariable UUID id) {
        Transfer transfer = transferUseCase.getTransferById(id);
        return ApiResponse.success("Transfer retrieved successfully",
                transferMapper.domainToResponse(transfer));
    }

    @PutMapping("/{id}/start")
    @Operation(
            summary = "Iniciar transferencia",
            description = "Inicia el proceso de transferencia cambiando el estado a IN_TRANSIT. " +
                    "Reserva el stock en la tienda origen y registra quién inició el proceso. " +
                    "Solo transferencias en estado PENDING pueden ser iniciadas."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transferencia iniciada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transferencia no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Estado de transferencia no permite iniciar"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "422", description = "Stock insuficiente para iniciar transferencia")
    })
    public ApiResponse<TransferResponseDTO> startTransfer(
            @PathVariable UUID id,
            @RequestParam String actor) {

        Transfer transfer = transferUseCase.startTransfer(id, actor);
        return ApiResponse.success("Transfer started successfully",
                transferMapper.domainToResponse(transfer));
    }

    @PutMapping("/{id}/complete")
    @Operation(
            summary = "Completar transferencia",
            description = "Completa la transferencia moviendo definitivamente el stock entre tiendas. " +
                    "Deduce el stock de la tienda origen y lo suma a la tienda destino. " +
                    "Solo transferencias en estado IN_TRANSIT pueden ser completadas."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transferencia completada exitosamente"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transferencia no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Estado de transferencia no permite completar")
    })
    public ApiResponse<TransferResponseDTO> completeTransfer(
            @PathVariable UUID id,
            @RequestParam String actor) {

        Transfer transfer = transferUseCase.completeTransfer(id, actor);
        return ApiResponse.success("Transfer completed successfully",
                transferMapper.domainToResponse(transfer));
    }

    @PutMapping("/{id}/fail")
    @Operation(
            summary = "Marcar transferencia como fallida",
            description = "Marca la transferencia como fallida y libera el stock reservado si aplica. " +
                    "Transferencias en estado PENDING o IN_TRANSIT pueden ser marcadas como fallidas. " +
                    "Si estaba IN_TRANSIT, se libera la reserva de stock."
    )
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Transferencia marcada como fallida"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Transferencia no encontrada"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Estado de transferencia no permite fallar")
    })
    public ApiResponse<TransferResponseDTO> failTransfer(
            @PathVariable UUID id,
            @RequestParam String actor) {

        Transfer transfer = transferUseCase.failTransfer(id, actor);
        return ApiResponse.success("Transfer failed successfully",
                transferMapper.domainToResponse(transfer));
    }
}