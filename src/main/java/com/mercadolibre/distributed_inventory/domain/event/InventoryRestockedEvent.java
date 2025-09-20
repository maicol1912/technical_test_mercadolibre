package com.mercadolibre.distributed_inventory.domain.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class InventoryRestockedEvent extends DomainEvent {
    private UUID productId;
    private UUID storeId;
    private Integer previousQuantity;
    private Integer newQuantity;
    private Integer addedQuantity;
    private String actor;
    private String referenceId;

    private RestockType restockType;
    private RestockSource source;
    private String supplierName;
    private String supplierCode;
    private String purchaseOrderRef;
    private String batchNumber;
    private String lotNumber;

    private BigDecimal unitCost;
    private BigDecimal totalCost;
    private String currency;

    private Instant receivedAt;
    private Instant expiryDate;
    private Instant manufactureDate;

    private QualityStatus qualityStatus;
    private String qualityNotes;
    private Boolean requiresInspection;
    private String conditionNotes;

    public enum RestockType {
        PURCHASE_ORDER("Orden de compra");

        private final String description;

        RestockType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum RestockSource {
        MAIN_WAREHOUSE("Almacén principal"),
        SUPPLIER_DIRECT("Directo del proveedor");

        private final String description;

        RestockSource(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum QualityStatus {
        APPROVED("Aprobado"),
        PENDING_INSPECTION("Pendiente inspección");

        private final String description;

        QualityStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public InventoryRestockedEvent(UUID productId, UUID storeId, Integer previousQuantity,
                                   Integer newQuantity, Integer addedQuantity, String actor) {
        this.productId = productId;
        this.storeId = storeId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.addedQuantity = addedQuantity;
        this.actor = actor;
        this.receivedAt = Instant.now();
        this.restockType = RestockType.PURCHASE_ORDER;
        this.source = RestockSource.MAIN_WAREHOUSE;
        this.qualityStatus = QualityStatus.APPROVED;
        this.requiresInspection = false;
        this.currency = "USD";
    }

    public InventoryRestockedEvent(UUID productId, UUID storeId, Integer previousQuantity,
                                   Integer newQuantity, Integer addedQuantity, String actor,
                                   String purchaseOrderRef, String supplierName,
                                   BigDecimal unitCost) {
        this.productId = productId;
        this.storeId = storeId;
        this.previousQuantity = previousQuantity;
        this.newQuantity = newQuantity;
        this.addedQuantity = addedQuantity;
        this.actor = actor;
        this.purchaseOrderRef = purchaseOrderRef;
        this.supplierName = supplierName;
        this.unitCost = unitCost;
        this.totalCost = unitCost.multiply(BigDecimal.valueOf(addedQuantity));
        this.currency = "USD";
        this.receivedAt = Instant.now();
        this.restockType = RestockType.PURCHASE_ORDER;
        this.source = RestockSource.SUPPLIER_DIRECT;
        this.qualityStatus = QualityStatus.PENDING_INSPECTION;
        this.requiresInspection = true;
    }

    @Override
    public String toString() {
        return String.format("InventoryRestockedEvent{product=%s, store=%s, added=%d, type=%s, actor=%s}",
                productId, storeId, addedQuantity, restockType, actor);
    }
}