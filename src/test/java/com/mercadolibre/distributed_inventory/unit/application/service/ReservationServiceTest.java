package com.mercadolibre.distributed_inventory.unit.application.service;

import com.mercadolibre.distributed_inventory.application.service.ReservationService;
import com.mercadolibre.distributed_inventory.domain.event.SaleConfirmedEvent;
import com.mercadolibre.distributed_inventory.domain.event.StockReservedEvent;
import com.mercadolibre.distributed_inventory.domain.exception.InsufficientStockException;
import com.mercadolibre.distributed_inventory.domain.exception.InvalidReservationException;
import com.mercadolibre.distributed_inventory.domain.model.InventoryItem;
import com.mercadolibre.distributed_inventory.domain.model.InventoryTransaction;
import com.mercadolibre.distributed_inventory.domain.model.Reservation;
import com.mercadolibre.distributed_inventory.domain.port.out.InventoryRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.ReservationRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.event.EventPublisherPort;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private InventoryRepositoryPort inventoryRepositoryPort;

    @Mock
    private ReservationRepositoryPort reservationRepositoryPort;

    @Mock
    private EventPublisherPort eventPublisher;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    void shouldReserveStockSuccessfully() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String orderRef = "ORDER-123";

        InventoryItem inventory = InventoryItem.builder()
                .id(UUID.randomUUID())
                .onHand(100)
                .available(80)
                .reserved(20)
                .committed(0)
                .version(1L)
                .build();

        Mockito.when(reservationRepositoryPort.findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId))
                .thenReturn(Optional.empty());
        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(inventory));
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        Mockito.when(reservationRepositoryPort.saveReservation(Mockito.any(Reservation.class)))
                .thenAnswer(invocation -> {
                    Reservation reservation = invocation.getArgument(0);
                    reservation.setId(UUID.randomUUID());
                    return reservation;
                });

        InventoryItem result = reservationService.reserveStock(storeId, productId, 30, orderRef);

        Assertions.assertThat(result.getAvailable()).isEqualTo(50);
        Assertions.assertThat(result.getReserved()).isEqualTo(50);
        Mockito.verify(eventPublisher).publish(Mockito.any(StockReservedEvent.class));
        Mockito.verify(inventoryRepositoryPort).saveTransaction(Mockito.any(InventoryTransaction.class));
    }

    @Test
    void shouldThrowExceptionWhenInsufficientStock() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String orderRef = "ORDER-124";

        InventoryItem inventory = InventoryItem.builder()
                .available(10)
                .build();

        Mockito.when(reservationRepositoryPort.findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId))
                .thenReturn(Optional.empty());
        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(inventory));

        Assertions.assertThatThrownBy(() ->
                reservationService.reserveStock(storeId, productId, 20, orderRef)
        ).isInstanceOf(InsufficientStockException.class);
    }

    @Test
    void shouldThrowExceptionWhenReservationAlreadyExists() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String orderRef = "ORDER-125";

        Reservation existingReservation = Reservation.builder()
                .id(UUID.randomUUID())
                .build();

        Mockito.when(reservationRepositoryPort.findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId))
                .thenReturn(Optional.of(existingReservation));

        Assertions.assertThatThrownBy(() ->
                reservationService.reserveStock(storeId, productId, 10, orderRef)
        ).isInstanceOf(InvalidReservationException.class);
    }

    @Test
    void shouldConfirmSaleSuccessfully() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        String orderRef = "ORDER-126";

        InventoryItem inventory = InventoryItem.builder()
                .id(UUID.randomUUID())
                .onHand(100)
                .available(50)
                .reserved(30)
                .committed(20)
                .version(1L)
                .build();

        Reservation reservation = Reservation.builder()
                .id(UUID.randomUUID())
                .status(Reservation.Status.ACTIVE)
                .qty(25)
                .build();

        Mockito.when(inventoryRepositoryPort.findByProductIdAndStoreIdWithLock(productId, storeId))
                .thenReturn(Optional.of(inventory));
        Mockito.when(reservationRepositoryPort.findActiveReservationByOrderRefAndProduct(orderRef, productId, storeId))
                .thenReturn(Optional.of(reservation));
        Mockito.when(inventoryRepositoryPort.saveWithLock(Mockito.any(InventoryItem.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        InventoryItem result = reservationService.confirmSale(storeId, productId, 25, orderRef);

        Assertions.assertThat(result.getOnHand()).isEqualTo(75);
        Assertions.assertThat(result.getReserved()).isEqualTo(5);
        Assertions.assertThat(result.getCommitted()).isEqualTo(45);
        Mockito.verify(eventPublisher).publish(Mockito.any(SaleConfirmedEvent.class));
    }
}
