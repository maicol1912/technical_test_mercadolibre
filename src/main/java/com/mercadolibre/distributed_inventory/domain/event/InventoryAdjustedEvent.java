package com.mercadolibre.distributed_inventory.domain.event;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryAdjustedEvent extends DomainEvent {
    private UUID productId;
    private UUID storeId;
    private Integer previousQuantity;
    private Integer newQuantity;
    private Integer adjustment;
    private String operation;
    private String actor;
    private String referenceId;
    private String reason;
    private AdjustmentType type;
    private AdjustmentSource source;

    @Getter
    public enum AdjustmentType {
        MANUAL("Ajuste manual");

        private final String description;

        AdjustmentType(String description) {
            this.description = description;
        }
    }

    public enum AdjustmentSource {
        WEB_ADMIN("Administración web");

        private final String description;

        AdjustmentSource(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }
    public InventoryAdjustedEvent(UUID productId, UUID storeId, Integer previousQuantity,
                                  Integer newQuantity, Integer adjustment, String actor, String referenceId) {
        this.productId = productId;
        this.storeId = storeId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.adjustment = adjustment;
        this.actor = actor;
        this.referenceId = referenceId;
        this.operation = adjustment > 0 ? "ADD" : "SUBTRACT";
        this.type = AdjustmentType.MANUAL;
        this.source = AdjustmentSource.WEB_ADMIN;
    }
    public InventoryAdjustedEvent(UUID productId, UUID storeId, Integer previousQuantity,
                                  Integer newQuantity, Integer adjustment, String operation,
                                  String actor, String referenceId, String reason,
                                  AdjustmentType type, AdjustmentSource source) {
        this.productId = productId;
        this.storeId = storeId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.adjustment = adjustment;
        this.operation = operation;
        this.actor = actor;
        this.referenceId = referenceId;
        this.reason = reason;
        this.type = type;
        this.source = source;
    }

    public boolean isStockIncrease() {
        return adjustment != null && adjustment > 0;
    }

    public Integer getAbsoluteAdjustment() {
        return adjustment != null ? Math.abs(adjustment) : 0;
    }

    public boolean isSignificantAdjustment() {
        if (previousQuantity == null || previousQuantity == 0 || adjustment == null) {
            return false;
        }
        double percentage = Math.abs(adjustment.doubleValue()) / previousQuantity * 100;
        return percentage > 10.0;
    }

    public boolean isCriticalAdjustment() {
        if (previousQuantity == null || previousQuantity == 0 || adjustment == null) {
            return false;
        }
        double percentage = Math.abs(adjustment.doubleValue()) / previousQuantity * 100;
        return percentage > 50.0;
    }

    @Override
    public String toString() {
        return String.format("InventoryAdjustedEvent{product=%s, store=%s, adjustment=%+d, actor=%s, type=%s}",
                productId, storeId, adjustment, actor, type);
    }
}