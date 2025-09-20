package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Reservation;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ReservationEntity;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public Reservation entityToDomain(ReservationEntity entity) {
        if (entity == null) return null;

        return Reservation.builder()
                .id(entity.getId())
                .storeId(entity.getStoreId())
                .productId(entity.getProductId())
                .qty(entity.getQty())
                .status(mapStatusEntityToDomain(entity.getStatus()))
                .orderRef(entity.getOrderRef())
                .customerId(entity.getCustomerId())
                .expiresAt(entity.getExpiresAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public ReservationEntity domainToEntity(Reservation domain) {
        if (domain == null) return null;

        return ReservationEntity.builder()
                .id(domain.getId())
                .storeId(domain.getStoreId())
                .productId(domain.getProductId())
                .qty(domain.getQty())
                .status(mapStatusDomainToEntity(domain.getStatus()))
                .orderRef(domain.getOrderRef())
                .customerId(domain.getCustomerId())
                .expiresAt(domain.getExpiresAt())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    private Reservation.Status mapStatusEntityToDomain(ReservationEntity.Status status) {
        if (status == null) return null;
        return Reservation.Status.valueOf(status.name());
    }

    private ReservationEntity.Status mapStatusDomainToEntity(Reservation.Status status) {
        if (status == null) return null;
        return ReservationEntity.Status.valueOf(status.name());
    }

    public Reservation reservationEntityToDomain(ReservationEntity entity) {
        return Reservation.builder()
                .id(entity.getId())
                .storeId(entity.getStoreId())
                .productId(entity.getProductId())
                .qty(entity.getQty())
                .status(mapReservationStatus(entity.getStatus()))
                .orderRef(entity.getOrderRef())
                .customerId(entity.getCustomerId())
                .expiresAt(entity.getExpiresAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public ReservationEntity reservationDomainToEntity(Reservation domain) {
        return ReservationEntity.builder()
                .id(domain.getId())
                .storeId(domain.getStoreId())
                .productId(domain.getProductId())
                .qty(domain.getQty())
                .status(mapReservationStatusToEntity(domain.getStatus()))
                .orderRef(domain.getOrderRef())
                .customerId(domain.getCustomerId())
                .expiresAt(domain.getExpiresAt())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }

    private Reservation.Status mapReservationStatus(ReservationEntity.Status entityStatus) {
        if (entityStatus == null) return Reservation.Status.ACTIVE;
        return switch (entityStatus) {
            case ACTIVE -> Reservation.Status.ACTIVE;
            case COMMITTED -> Reservation.Status.COMMITTED;
            case CANCELLED -> Reservation.Status.CANCELLED;
            case EXPIRED -> Reservation.Status.EXPIRED;
            case PARTIAL -> Reservation.Status.PARTIAL;
            case EXTENDED -> Reservation.Status.EXTENDED;
        };
    }

    private ReservationEntity.Status mapReservationStatusToEntity(Reservation.Status domainStatus) {
        if (domainStatus == null) return ReservationEntity.Status.ACTIVE;
        return switch (domainStatus) {
            case ACTIVE -> ReservationEntity.Status.ACTIVE;
            case COMMITTED -> ReservationEntity.Status.COMMITTED;
            case CANCELLED -> ReservationEntity.Status.CANCELLED;
            case EXPIRED -> ReservationEntity.Status.EXPIRED;
            case EXTENDED -> null;
            case PARTIAL -> null;
        };
    }
}

