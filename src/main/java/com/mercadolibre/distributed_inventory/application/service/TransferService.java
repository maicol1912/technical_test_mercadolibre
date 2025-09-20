package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.event.DomainEvent;
import com.mercadolibre.distributed_inventory.domain.event.TransferCreatedEvent;
import com.mercadolibre.distributed_inventory.domain.event.TransferCompletedEvent;
import com.mercadolibre.distributed_inventory.domain.exception.InsufficientStockException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.exception.InventoryOperationException;
import com.mercadolibre.distributed_inventory.domain.exception.ValidateDomainException;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.model.Transfer;
import com.mercadolibre.distributed_inventory.domain.port.in.TransferUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.TransferRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event.EventPublisherPort;
import com.mercadolibre.distributed_inventory.shared.annotation.DistributedLock;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransferService implements TransferUseCase {

    private final TransferRepositoryPort transferRepositoryPort;
    private final InventoryRepositoryPort inventoryRepositoryPort;
    private final ProductRepositoryPort productRepositoryPort;
    private final StoreRepositoryPort storeRepositoryPort;
    private final EventPublisherPort eventPublisher;

    @Override
    @Transactional
    @Retry(name = "transfer-operation", fallbackMethod = "createTransferFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "createTransferFallback")
    public Transfer createTransfer(UUID fromStoreId, UUID toStoreId, UUID productId,
                                   Integer quantity, String requestedBy) {
        log.info("Creating transfer: {} units of product {} from store {} to store {}",
                quantity, productId, fromStoreId, toStoreId);

        if (fromStoreId.equals(toStoreId)) {
            throw new IllegalArgumentException("Cannot transfer to the same store");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Transfer quantity must be positive");
        }

        InventoryItem sourceInventory = inventoryRepositoryPort
                .findByProductIdAndStoreId(productId, fromStoreId)
                .orElseThrow(() -> new NotFoundException("inventory",
                        "productId " + productId + " in storeId " + fromStoreId));

        if (sourceInventory.getAvailable() < quantity) {
            throw new InsufficientStockException(productId, fromStoreId, quantity,
                    sourceInventory.getAvailable());
        }
        Store fromStore = storeRepositoryPort.findById(fromStoreId).orElseThrow(() -> new NotFoundException("store","not found with id: "+ fromStoreId));
        Store toStore = storeRepositoryPort.findById(toStoreId).orElseThrow(() -> new NotFoundException("store","not found with id: "+ toStoreId));
        Product product = productRepositoryPort.findById(productId).orElseThrow(() -> new NotFoundException("product","not found with id: "+ productId));

        Transfer transfer = Transfer.builder()
                .fromStore(fromStore)
                .toStore(toStore)
                .product(product)
                .qty(quantity)
                .status(Transfer.Status.PENDING)
                .requestedBy(requestedBy)
                .requestedAt(LocalDateTime.now())
                .build();

        Transfer savedTransfer = transferRepositoryPort.save(transfer);

        publishTransferEvent(new TransferCreatedEvent(
                savedTransfer.getId(), fromStoreId, toStoreId, productId, quantity));

        log.info("Transfer created successfully with ID: {}", savedTransfer.getId());
        return savedTransfer;
    }

    @Override
    @CircuitBreaker(name = "inventory-service")
    public List<Transfer> getAllTransfers(UUID storeId, UUID productId, Transfer.Status status) {
        return transferRepositoryPort.findByFilters(storeId, productId, status);
    }

    @Override
    @CircuitBreaker(name = "inventory-service")
    public Transfer getTransferById(UUID transferId) {
        return transferRepositoryPort.findById(transferId)
                .orElseThrow(() -> new NotFoundException("transfer", "id " + transferId));
    }

    @Override
    @Transactional
    @DistributedLock(key = "'transfer-start-' + #transferId")
    @Retry(name = "transfer-operation", fallbackMethod = "startTransferFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "startTransferFallback")
    public Transfer startTransfer(UUID transferId, String actor) {
        log.info("Starting transfer {} by {}", transferId, actor);

        Transfer transfer = getTransferById(transferId);

        if (!transfer.canStart()) {
            throw new InventoryOperationException("Transfer cannot be started from status: " + transfer.getStatus());
        }

        InventoryItem sourceInventory = inventoryRepositoryPort
                .findByProductIdAndStoreIdWithLock(transfer.getProduct().getId(), transfer.getFromStore().getId())
                .orElseThrow(() -> new NotFoundException("inventory",
                        "productId " + transfer.getProduct().getId() + " in storeId " + transfer.getFromStore().getId()));

        if (!sourceInventory.canReserve(transfer.getQty())) {
            throw new InsufficientStockException(transfer.getProduct().getId(), transfer.getFromStore().getId(),
                    transfer.getQty(), sourceInventory.getAvailable());
        }

        sourceInventory.reserveStock(transfer.getQty());
        inventoryRepositoryPort.saveWithLock(sourceInventory);

        transfer.start(actor);
        Transfer savedTransfer = transferRepositoryPort.save(transfer);

        log.info("Transfer {} started successfully", transferId);
        return savedTransfer;
    }

    @Override
    @Transactional
    @DistributedLock(key = "'transfer-complete-' + #transferId")
    @Retry(name = "transfer-operation", fallbackMethod = "completeTransferFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "completeTransferFallback")
    public Transfer completeTransfer(UUID transferId, String actor) {
        log.info("Completing transfer {} by {}", transferId, actor);

        Transfer transfer = getTransferById(transferId);

        if (!transfer.canComplete()) {
            throw new InventoryOperationException("Transfer cannot be completed from status: " + transfer.getStatus());
        }

        InventoryItem sourceInventory = inventoryRepositoryPort
                .findByProductIdAndStoreIdWithLock(transfer.getProduct().getId(), transfer.getFromStore().getId())
                .orElseThrow(() -> new NotFoundException("source inventory",
                        transfer.getProduct().getId() + " in " + transfer.getFromStore().getId()));

        InventoryItem destInventory = inventoryRepositoryPort
                .findByProductIdAndStoreIdWithLock(transfer.getProduct().getId(), transfer.getToStore().getId())
                .orElse(createNewInventoryItem(transfer.getProduct().getId(), transfer.getToStore().getId()));

        sourceInventory.confirmSale(transfer.getQty());
        destInventory.addStock(transfer.getQty());

        inventoryRepositoryPort.saveWithLock(sourceInventory);
        inventoryRepositoryPort.saveWithLock(destInventory);

        transfer.complete(actor);
        Transfer savedTransfer = transferRepositoryPort.save(transfer);

        this.publishTransferEvent(new TransferCompletedEvent(
                transfer.getId(), transfer.getFromStore().getId(), transfer.getToStore().getId(),
                transfer.getProduct().getId(), transfer.getQty()));

        log.info("Transfer {} completed successfully", transferId);
        return savedTransfer;
    }

    @Override
    @Transactional
    @DistributedLock(key = "'transfer-fail-' + #transferId")
    @Retry(name = "transfer-operation", fallbackMethod = "failTransferFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "failTransferFallback")
    public Transfer failTransfer(UUID transferId, String actor) {
        log.info("Failing transfer {} by {}", transferId, actor);

        Transfer transfer = getTransferById(transferId);

        if (!transfer.canFail()) {
            throw new InventoryOperationException("Transfer cannot be failed from status: " + transfer.getStatus());
        }

        if (transfer.getStatus() == Transfer.Status.IN_TRANSIT) {
            InventoryItem sourceInventory = inventoryRepositoryPort
                    .findByProductIdAndStoreIdWithLock(transfer.getProduct().getId(), transfer.getFromStore().getId())
                    .orElseThrow(() -> new NotFoundException("inventory",
                            transfer.getProduct().getId() + " in " + transfer.getFromStore().getId()));

            sourceInventory.releaseStock(transfer.getQty());
            inventoryRepositoryPort.saveWithLock(sourceInventory);
        }

        transfer.fail(actor);
        Transfer savedTransfer = transferRepositoryPort.save(transfer);

        log.info("Transfer {} failed", transferId);
        return savedTransfer;
    }

    @CircuitBreaker(name = "event-publisher", fallbackMethod = "eventPublishFallback")
    private void publishTransferEvent(DomainEvent event) {
        try {
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish transfer event: {}, will be handled by fallback", e.getMessage());
            throw e;
        }
    }

    private InventoryItem createNewInventoryItem(UUID productId, UUID storeId) {
        return InventoryItem.builder()
                .productId(productId)
                .storeId(storeId)
                .onHand(0)
                .available(0)
                .reserved(0)
                .committed(0)
                .inTransit(0)
                .version(0L)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public Transfer createTransferFallback(UUID fromStoreId, UUID toStoreId, UUID productId,
                                           Integer quantity, String requestedBy, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Create transfer fallback triggered for product {} from store {} to store {}: {}",
                productId, fromStoreId, toStoreId, ex.getMessage());

        throw new InventoryOperationException("Transfer creation failed due to system issues", ex);
    }

    public Transfer startTransferFallback(UUID transferId, String actor, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Start transfer fallback triggered for transfer {}: {}", transferId, ex.getMessage());

        try {
            Transfer transfer = transferRepositoryPort.findById(transferId)
                    .orElseThrow(() -> new NotFoundException("transfer", "id " + transferId));

            if (transfer.getStatus() == Transfer.Status.IN_TRANSIT) {
                log.info("Transfer {} was already in transit, returning current state", transferId);
                return transfer;
            }

            throw new InventoryOperationException("Transfer start operation failed", ex);

        } catch (Exception e) {
            throw new InventoryOperationException("Transfer start completely failed", ex);
        }
    }

    public Transfer completeTransferFallback(UUID transferId, String actor, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Complete transfer fallback triggered for transfer {}: {}", transferId, ex.getMessage());

        try {
            Transfer transfer = transferRepositoryPort.findById(transferId)
                    .orElseThrow(() -> new NotFoundException("transfer", "id " + transferId));

            if (transfer.getStatus() == Transfer.Status.COMPLETED) {
                log.info("Transfer {} was already completed, returning current state", transferId);
                return transfer;
            }

            throw new InventoryOperationException("Transfer completion failed", ex);

        } catch (Exception e) {
            throw new InventoryOperationException("Transfer completion completely failed", ex);
        }
    }

    public Transfer failTransferFallback(UUID transferId, String actor, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Fail transfer fallback triggered for transfer {}: {}", transferId, ex.getMessage());

        try {
            Transfer transfer = transferRepositoryPort.findById(transferId)
                    .orElseThrow(() -> new NotFoundException("transfer", "id " + transferId));

            if (transfer.getStatus() == Transfer.Status.FAILED) {
                log.info("Transfer {} was already failed, returning current state", transferId);
                return transfer;
            }

            throw new InventoryOperationException("Transfer fail operation failed", ex);

        } catch (Exception e) {
            throw new InventoryOperationException("Transfer fail completely failed", ex);
        }
    }

    public void eventPublishFallback(Object event, Exception ex) {
        ValidateDomainException.validate(ex);
        log.warn("Transfer event publishing circuit breaker active - event will be lost: {} - Error: {}",
                event.getClass().getSimpleName(), ex.getMessage());
    }
}
