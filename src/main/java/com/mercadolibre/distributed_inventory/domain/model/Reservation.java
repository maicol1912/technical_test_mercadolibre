package com.mercadolibre.distributed_inventory.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {
    private UUID id;
    private UUID storeId;
    private UUID productId;
    private Integer qty;
    private Status status;
    private String orderRef;
    private String customerId;
    private String customerEmail;
    private ReservationType type;
    private Priority priority;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Instant expiresAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime cancelledAt;

    private String createdBy;
    private String cancelReason;
    private String notes;
    private Integer originalQuantity;

    private boolean autoExpire;
    private boolean extendable;
    private Integer maxExtensions;
    private Integer currentExtensions;

    public enum Status {
        ACTIVE("Reserva activa"),
        COMMITTED("Confirmada como venta"),
        CANCELLED("Cancelada manualmente"),
        EXPIRED("Expirada por TTL"),
        EXTENDED("Extendida"),
        PARTIAL("Partial");

        private final String description;

        Status(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum ReservationType {
        ONLINE_ORDER("Orden en línea"),
        IN_STORE_HOLD("Retención en tienda"),
        LAYAWAY("Apartado"),
        WHOLESALE("Venta mayorista"),
        TRANSFER_PREP("Preparación transferencia"),
        PROMOTION("Promoción especial");

        private final String description;

        ReservationType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum Priority {
        LOW(1, "Baja prioridad"),
        NORMAL(2, "Prioridad normal"),
        HIGH(3, "Alta prioridad"),
        CRITICAL(4, "Crítica");

        private final int level;
        private final String description;

        Priority(int level, String description) {
            this.level = level;
            this.description = description;
        }

        public int getLevel() {
            return level;
        }

        public String getDescription() {
            return description;
        }
    }

    public boolean isExpired() {
        if (expiresAt == null) {
            return false;
        }
        return Instant.now().isAfter(expiresAt);
    }

    public boolean isActive() {
        return status == Status.ACTIVE && !isExpired();
    }

    public boolean canBeCancelled() {
        return status == Status.ACTIVE || status == Status.EXTENDED;
    }

    public boolean canBeConfirmed() {
        return isActive() && (status == Status.ACTIVE || status == Status.EXTENDED);
    }

    public boolean canBeExtended() {
        if (!extendable || maxExtensions == null || currentExtensions == null) {
            return false;
        }
        return isActive() && currentExtensions < maxExtensions;
    }

    public long getMinutesUntilExpiration() {
        if (expiresAt == null || isExpired()) {
            return 0;
        }
        return ChronoUnit.MINUTES.between(LocalDateTime.now(), expiresAt);
    }

    public boolean isNearExpiration() {
        return getMinutesUntilExpiration() <= 15 && getMinutesUntilExpiration() > 0;
    }

    public void cancel(String reason, String actor) {
        if (!canBeCancelled()) {
            throw new IllegalStateException("Reservation cannot be cancelled in current status: " + status);
        }
        this.status = Status.CANCELLED;
        this.cancelReason = reason;
        this.cancelledAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        if (notes == null) {
            this.notes = "Cancelled by: " + actor;
        } else {
            this.notes += "; Cancelled by: " + actor;
        }
    }

    public void commit(String actor) {
        if (!canBeConfirmed()) {
            throw new IllegalStateException("Reservation cannot be confirmed in current status: " + status);
        }
        this.status = Status.COMMITTED;
        this.confirmedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

        if (notes == null) {
            this.notes = "Confirmed by: " + actor;
        } else {
            this.notes += "; Confirmed by: " + actor;
        }
    }

    public void expire() {
        if (status != Status.ACTIVE && status != Status.EXTENDED) {
            throw new IllegalStateException("Only active reservations can expire");
        }
        this.status = Status.EXPIRED;
        this.updatedAt = LocalDateTime.now();
    }

    public void extend(int additionalMinutes, String actor) {
        if (!canBeExtended()) {
            throw new IllegalStateException("Reservation cannot be extended");
        }

        this.expiresAt = this.expiresAt.plusSeconds(additionalMinutes * 60);
        this.status = Status.EXTENDED;
        this.currentExtensions = (this.currentExtensions != null ? this.currentExtensions : 0) + 1;
        this.updatedAt = LocalDateTime.now();

        String extensionNote = String.format("Extended %d minutes by %s", additionalMinutes, actor);
        if (notes == null) {
            this.notes = extensionNote;
        } else {
            this.notes += "; " + extensionNote;
        }
    }

    public void usePartially(int usedQuantity, String actor) {
        if (usedQuantity >= qty) {
            throw new IllegalArgumentException("Used quantity cannot be greater than or equal to reserved quantity");
        }
        if (usedQuantity <= 0) {
            throw new IllegalArgumentException("Used quantity must be positive");
        }

        if (originalQuantity == null) {
            this.originalQuantity = this.qty;
        }

        this.qty -= usedQuantity;
        this.status = Status.PARTIAL;
        this.updatedAt = LocalDateTime.now();

        String partialNote = String.format("Partially used: %d units by %s", usedQuantity, actor);
        if (notes == null) {
            this.notes = partialNote;
        } else {
            this.notes += "; " + partialNote;
        }
    }

    public static Reservation createStandard(UUID storeId, UUID productId, Integer qty,
                                             String orderRef, String customerId) {
        return Reservation.builder()
                .id(UUID.randomUUID())
                .storeId(storeId)
                .productId(productId)
                .qty(qty)
                .status(Status.ACTIVE)
                .orderRef(orderRef)
                .customerId(customerId)
                .type(ReservationType.ONLINE_ORDER)
                .priority(Priority.NORMAL)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .expiresAt(Instant.now().plusSeconds(1800))
                .autoExpire(true)
                .extendable(true)
                .maxExtensions(2)
                .currentExtensions(0)
                .createdBy("SYSTEM")
                .build();
    }

    public static Reservation createHighPriority(UUID storeId, UUID productId, Integer qty,
                                                 String orderRef, String customerId, int ttlMinutes) {
        return Reservation.builder()
                .id(UUID.randomUUID())
                .storeId(storeId)
                .productId(productId)
                .qty(qty)
                .status(Status.ACTIVE)
                .orderRef(orderRef)
                .customerId(customerId)
                .type(ReservationType.WHOLESALE)
                .priority(Priority.HIGH)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .expiresAt(Instant.now().plusSeconds(ttlMinutes * 60L))
                .autoExpire(true)
                .extendable(true)
                .maxExtensions(5)
                .currentExtensions(0)
                .createdBy("SYSTEM")
                .build();
    }

    public static Reservation createLayaway(UUID storeId, UUID productId, Integer qty,
                                            String orderRef, String customerId) {
        return Reservation.builder()
                .id(UUID.randomUUID())
                .storeId(storeId)
                .productId(productId)
                .qty(qty)
                .status(Status.ACTIVE)
                .orderRef(orderRef)
                .customerId(customerId)
                .type(ReservationType.LAYAWAY)
                .priority(Priority.LOW)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .expiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .autoExpire(false)
                .extendable(true)
                .maxExtensions(10)
                .currentExtensions(0)
                .createdBy("STORE_STAFF")
                .build();
    }

    @Override
    public String toString() {
        return String.format("Reservation{id=%s, order=%s, product=%s, qty=%d, status=%s, expires=%s}",
                id, orderRef, productId, qty, status,
                expiresAt != null ? expiresAt.toString() : "never");
    }
}