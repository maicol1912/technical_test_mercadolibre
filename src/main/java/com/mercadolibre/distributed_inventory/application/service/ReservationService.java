package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.event.DomainEvent;
import com.mercadolibre.distributed_inventory.domain.event.SaleConfirmedEvent;
import com.mercadolibre.distributed_inventory.domain.event.StockReleasedEvent;
import com.mercadolibre.distributed_inventory.domain.event.StockReservedEvent;
import com.mercadolibre.distributed_inventory.domain.exception.*;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.InventoryTransaction;
import com.mercadolibre.distributed_inventory.domain.model.Reservation;
import com.mercadolibre.distributed_inventory.domain.port.in.ReservationUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ReservationRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event.EventPublisherPort;
import com.mercadolibre.distributed_inventory.shared.annotation.DistributedLock;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@AllArgsConstructor
public class ReservationService implements ReservationUseCase {

    private final InventoryRepositoryPort inventoryRepositoryPort;
    private final ReservationRepositoryPort reservationRepositoryPort;
    private final EventPublisherPort eventPublisher;

    @Override
    @Transactional
    @DistributedLock(key = "'reserve-inventory-' + #storeId + '-' + #productId")
    @Retry(name = "reservation-operation", fallbackMethod = "reserveStockFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "reserveStockFallback")
    public InventoryItem reserveStock(UUID storeId, UUID productId, int qty, String orderRef) {
        log.info("Reserving {} units of product {} at store {} for order {}",
                qty, productId, storeId, orderRef);

        try {
            this.reservationRepositoryPort.findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId)
                    .ifPresent(existing -> {
                        throw new InvalidReservationException(
                                String.format("Active reservation already exists for order: %s, product: %s, store: %s",
                                        orderRef, productId, storeId),
                                productId, storeId, qty);
                    });

            InventoryItem inventory = this.inventoryRepositoryPort
                    .findByProductIdAndStoreIdWithLock(productId, storeId)
                    .orElseThrow(() -> new NotFoundException("inventory",
                            String.format("productId %s and storeId %s", productId, storeId)));

            if (!inventory.canReserve(qty)) {
                throw new InsufficientStockException(
                        productId, storeId, qty, inventory.getAvailable());
            }

            inventory.reserveStock(qty);
            InventoryItem savedInventory = this.inventoryRepositoryPort.saveWithLock(inventory);

            Reservation stockReservation = Reservation.builder()
                    .storeId(storeId)
                    .productId(productId)
                    .qty(qty)
                    .status(Reservation.Status.ACTIVE)
                    .orderRef(orderRef)
                    .expiresAt(Instant.now().plusSeconds(1800))
                    .createdAt(LocalDateTime.now())
                    .updatedAt(LocalDateTime.now())
                    .build();

            this.reservationRepositoryPort.saveReservation(stockReservation);

            InventoryTransaction transaction = InventoryTransaction.builder()
                    .inventoryItemId(savedInventory.getId())
                    .productId(productId)
                    .storeId(storeId)
                    .type(InventoryTransaction.TransactionType.RESERVE)
                    .quantity(qty)
                    .balanceAfter(savedInventory.getAvailable())
                    .actor("SYSTEM")
                    .referenceId(orderRef)
                    .notes(String.format("Stock reserved for order %s, product %s", orderRef, productId))
                    .createdAt(LocalDateTime.now())
                    .build();

            this.inventoryRepositoryPort.saveTransaction(transaction);

            this.publishReservationEvent(new StockReservedEvent(
                    stockReservation.getId(), productId, storeId, qty, orderRef));

            log.info("Stock reserved successfully. Reservation ID: {}, Available stock: {}",
                    stockReservation.getId(), savedInventory.getAvailable());

            return savedInventory;

        } catch (NotFoundException | InsufficientStockException | InvalidReservationException e) {
            log.warn("Cannot reserve stock for product {} at store {}: {}",
                    productId, storeId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Failed to reserve stock for product {} at store {}: {}",
                    productId, storeId, e.getMessage(), e);
            throw new InventoryOperationException("Stock reservation failed", e);
        }
    }

    @Override
    @Transactional
    @DistributedLock(key = "'release-inventory-' + #storeId + '-' + #productId")
    @Retry(name = "reservation-operation", fallbackMethod = "releaseStockFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "releaseStockFallback")
    public InventoryItem releaseStock(UUID storeId, UUID productId, int qty, String orderRef) {
        log.info("Releasing {} units of product {} at store {} for order {}",
                qty, productId, storeId, orderRef);

        try {
            InventoryItem inventory = this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseThrow(() -> new NotFoundException("inventory",
                            String.format("productId %s and storeId %s", productId, storeId)));

            if (inventory.getReserved() < qty) {
                throw new InvalidReservationException(
                        "Insufficient reserved stock to release", productId, storeId, qty);
            }

            Reservation stockReservation = this.reservationRepositoryPort
                    .findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId)
                    .orElseThrow(() -> new NotFoundException("reservation",
                            String.format("orderRef %s, productId %s, storeId %s", orderRef, productId, storeId)));

            if (!stockReservation.isActive()) {
                throw new InvalidReservationException(
                        "Cannot release inactive reservation", productId, storeId, qty);
            }

            if (!stockReservation.getQty().equals(qty)) {
                throw new InvalidReservationException(
                        String.format("Quantity mismatch: reservation has %d, trying to release %d",
                                stockReservation.getQty(), qty), productId, storeId, qty);
            }

            inventory.releaseStock(qty);
            InventoryItem savedInventory = this.inventoryRepositoryPort.saveWithLock(inventory);

            stockReservation.cancel("Released by user request", "system");
            this.reservationRepositoryPort.saveReservation(stockReservation);

            InventoryTransaction transaction = InventoryTransaction.builder()
                    .inventoryItemId(savedInventory.getId())
                    .productId(productId)
                    .storeId(storeId)
                    .type(InventoryTransaction.TransactionType.RELEASE)
                    .quantity(qty)
                    .balanceAfter(savedInventory.getAvailable())
                    .actor("SYSTEM")
                    .referenceId(orderRef)
                    .notes(String.format("Stock released from reservation %s", stockReservation.getId()))
                    .createdAt(LocalDateTime.now())
                    .build();

            this.inventoryRepositoryPort.saveTransaction(transaction);

            this.publishReservationEvent(new StockReleasedEvent(
                    stockReservation.getId(), productId, storeId, qty, "CANCELLED"));

            log.info("Stock released successfully. Available stock: {}",
                    savedInventory.getAvailable());

            return savedInventory;

        } catch (InvalidReservationException | NotFoundException e) {
            log.warn("Cannot release stock for product {} at store {}: {}",
                    productId, storeId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Failed to release stock for product {} at store {}: {}",
                    productId, storeId, e.getMessage(), e);
            throw new InventoryOperationException("Stock release failed", e);
        }
    }

    @Override
    @Transactional
    @DistributedLock(key = "'confirm-inventory-' + #storeId + '-' + #productId")
    @Retry(name = "reservation-operation", fallbackMethod = "confirmSaleFallback")
    @CircuitBreaker(name = "inventory-service", fallbackMethod = "confirmSaleFallback")
    public InventoryItem confirmSale(UUID storeId, UUID productId, int qty, String orderRef) {
        log.info("Confirming sale of {} units of product {} at store {} for order {}",
                qty, productId, storeId, orderRef);

        try {
            InventoryItem inventory = this.inventoryRepositoryPort
                    .findByProductIdAndStoreIdWithLock(productId, storeId)
                    .orElseThrow(() -> new NotFoundException("inventory",
                            String.format("productId %s and storeId %s", productId, storeId)));

            if (inventory.getReserved() < qty) {
                throw new InvalidReservationException(
                        "Insufficient reserved stock to confirm sale", productId, storeId, qty);
            }

            Reservation stockReservation = this.reservationRepositoryPort
                    .findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId)
                    .orElseThrow(() -> new NotFoundException("reservation",
                            String.format("orderRef %s, productId %s, storeId %s", orderRef, productId, storeId)));

            if (!stockReservation.isActive()) {
                throw new InvalidReservationException(
                        "Cannot confirm inactive reservation", productId, storeId, qty);
            }

            if (!stockReservation.getQty().equals(qty)) {
                throw new InvalidReservationException(
                        String.format("Quantity mismatch: reservation has %d, trying to confirm %d",
                                stockReservation.getQty(), qty), productId, storeId, qty);
            }

            inventory.confirmSale(qty);
            InventoryItem savedInventory = this.inventoryRepositoryPort.saveWithLock(inventory);

            stockReservation.commit("system");
            this.reservationRepositoryPort.saveReservation(stockReservation);

            InventoryTransaction transaction = InventoryTransaction.builder()
                    .inventoryItemId(savedInventory.getId())
                    .productId(productId)
                    .storeId(storeId)
                    .type(InventoryTransaction.TransactionType.SALE)
                    .quantity(qty)
                    .balanceAfter(savedInventory.getOnHand())
                    .actor("SALES_SYSTEM")
                    .referenceId(orderRef)
                    .notes(String.format("Sale confirmed from reservation %s", stockReservation.getId()))
                    .createdAt(LocalDateTime.now())
                    .build();

            this.inventoryRepositoryPort.saveTransaction(transaction);

            this.publishReservationEvent(new SaleConfirmedEvent(
                    stockReservation.getId(), productId, storeId, qty, orderRef));

            log.info("Sale confirmed successfully. Remaining stock: {}",
                    savedInventory.getOnHand());

            return savedInventory;

        } catch (NotFoundException | InvalidReservationException e) {
            log.warn("Cannot confirm sale for product {} at store {}: {}",
                    productId, storeId, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Failed to confirm sale for product {} at store {}: {}",
                    productId, storeId, e.getMessage(), e);
            throw new InventoryOperationException("Sale confirmation failed", e);
        }
    }

    @CircuitBreaker(name = "event-publisher", fallbackMethod = "eventPublishFallback")
    private void publishReservationEvent(DomainEvent event) {
        try {
            eventPublisher.publish(event);
        } catch (Exception e) {
            log.warn("Failed to publish reservation event: {}, will be handled by fallback", e.getMessage());
            throw e;
        }
    }
    public InventoryItem reserveStockFallback(UUID storeId, UUID productId, int qty,
                                              String orderRef, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Reserve stock fallback triggered for product {} at store {}: {}",
                productId, storeId, ex.getMessage());

        try {
            return this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseThrow(() -> new InventoryOperationException(
                            "Reservation failed and inventory not found", ex));
        } catch (Exception e) {
            throw new InventoryOperationException("Reservation operation completely failed", ex);
        }
    }
    public InventoryItem releaseStockFallback(UUID storeId, UUID productId, int qty,
                                              String orderRef, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Release stock fallback triggered for product {} at store {}: {}",
                productId, storeId, ex.getMessage());

        try {
            return this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseThrow(() -> new InventoryOperationException(
                            "Release failed and inventory not found", ex));
        } catch (Exception e) {
            throw new InventoryOperationException("Release operation completely failed", ex);
        }
    }

    public InventoryItem confirmSaleFallback(UUID storeId, UUID productId, int qty,
                                             String orderRef, Exception ex) {
        ValidateDomainException.validate(ex);
        log.error("Confirm sale fallback triggered for product {} at store {}: {}",
                productId, storeId, ex.getMessage());

        try {
            return this.inventoryRepositoryPort
                    .findByProductIdAndStoreId(productId, storeId)
                    .orElseThrow(() -> new InventoryOperationException(
                            "Sale confirmation failed and inventory not found", ex));
        } catch (Exception e) {
            throw new InventoryOperationException("Sale confirmation completely failed", ex);
        }
    }

    public void eventPublishFallback(Object event, Exception ex) {
        ValidateDomainException.validate(ex);
        log.warn("Reservation event publishing circuit breaker active - event will be lost: {} - Error: {}",
                event.getClass().getSimpleName(), ex.getMessage());
    }
}