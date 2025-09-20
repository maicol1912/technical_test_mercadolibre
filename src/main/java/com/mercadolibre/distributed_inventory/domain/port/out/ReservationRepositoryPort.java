package com.mercadolibre.distributed_inventory.domain.port.out;

import com.mercadolibre.distributed_inventory.domain.model.Reservation;

import java.util.Optional;
import java.util.UUID;

public interface ReservationRepositoryPort {
    Reservation saveReservation(Reservation reservation);
    Optional<Reservation> findActiveReservationByOrderRefAndProduct(String orderRef, UUID productId, UUID storeId);
}
