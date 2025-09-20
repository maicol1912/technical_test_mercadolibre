package com.mercadolibre.distributed_inventory.unit.domain.model;

import com.mercadolibre.distributed_inventory.domain.model.Reservation;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class ReservationTest {
    @Test
    public void shouldCreateActiveReservation() {
        UUID storeId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        Reservation reservation = Reservation.createStandard(
                storeId, productId, 5, "ORDER-123", "CUSTOMER-456"
        );

        Assertions.assertThat(reservation.getStatus()).isEqualTo(Reservation.Status.ACTIVE);
        Assertions.assertThat(reservation.isActive()).isTrue();
        Assertions.assertThat(reservation.canBeConfirmed()).isTrue();
    }

    @Test
    public void shouldExpireReservationWhenPastExpiryDate() {
        Reservation reservation = Reservation.builder()
                .status(Reservation.Status.ACTIVE)
                .expiresAt(Instant.now().minusSeconds(3600))
                .build();

        Assertions.assertThat(reservation.isExpired()).isTrue();
        Assertions.assertThat(reservation.isActive()).isFalse();
    }

    @Test
    public void shouldCancelReservationCorrectly() {
        Reservation reservation = Reservation.builder()
                .status(Reservation.Status.ACTIVE)
                .build();

        reservation.cancel("User requested", "user123");

        Assertions.assertThat(reservation.getStatus()).isEqualTo(Reservation.Status.CANCELLED);
        Assertions.assertThat(reservation.getCancelReason()).isEqualTo("User requested");
        Assertions.assertThat(reservation.canBeCancelled()).isFalse();
    }
}
