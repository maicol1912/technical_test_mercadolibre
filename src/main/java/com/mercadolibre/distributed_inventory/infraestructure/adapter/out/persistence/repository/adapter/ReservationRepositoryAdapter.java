package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.model.Reservation;
import com.mercadolibre.distributed_inventory.domain.port.out.ReservationRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ReservationMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ReservationEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationRepositoryAdapter implements ReservationRepositoryPort {

    private final ReservationRepository reservationRepository;
    private final ReservationMapper reservationMapper;

    @Override
    public Reservation saveReservation(Reservation stockReservation) {
        log.debug("Saving reservation {}", stockReservation.getId());

        ReservationEntity entity = reservationMapper.reservationDomainToEntity(stockReservation);
        ReservationEntity savedEntity = reservationRepository.save(entity);

        return reservationMapper.reservationEntityToDomain(savedEntity);
    }

    @Override
    public Optional<Reservation> findActiveReservationByOrderRefAndProduct(String orderRef, UUID productId, UUID storeId) {
        log.debug("Finding active reservation by orderRef: {}, productId: {}, storeId: {}",
                orderRef, productId, storeId);
        return reservationRepository.findActiveReservationByOrderRefAndProductIdAndStoreId(orderRef, productId, storeId)
                .map(reservationMapper::entityToDomain);
    }
}
