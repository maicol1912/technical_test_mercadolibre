package com.mercadolibre.distributed_inventory.domain.event;

import com.mercadolibre.distributed_inventory.domain.model.Reservation;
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
public class SaleConfirmedEvent extends DomainEvent {
    private UUID reservationId;
    private UUID productId;
    private UUID storeId;
    private Integer quantity;
    private String orderRef;
    private String customerId;
    private String customerEmail;

    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private String currency;
    private PaymentMethod paymentMethod;
    private String paymentReference;

    private Integer stockAfterSale;
    private Integer previousReserved;
    private Integer previousCommitted;

    private String salesChannel;
    private String salesAgent;
    private Instant confirmedAt;
    private SaleType saleType;
    private Priority priority;

    public enum PaymentMethod {
        CASH("Efectivo"),
        CREDIT_CARD("Tarjeta de crédito");

        private final String description;

        PaymentMethod(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum SaleType {
        ONLINE("Venta en línea"),
        IN_STORE("Venta en tienda"),
        WHOLESALE("Venta mayorista");

        private final String description;

        SaleType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public enum Priority {
        LOW, NORMAL, HIGH, VIP
    }

    public SaleConfirmedEvent(UUID reservationId, UUID productId, UUID storeId,
                              Integer quantity, String orderRef) {
        this.reservationId = reservationId;
        this.productId = productId;
        this.storeId = storeId;
        this.quantity = quantity;
        this.orderRef = orderRef;
        this.confirmedAt = Instant.now();
        this.saleType = SaleType.ONLINE;
        this.priority = Priority.NORMAL;
    }

    public SaleConfirmedEvent(UUID reservationId, UUID productId, UUID storeId,
                              Integer quantity, String orderRef, String customerId,
                              BigDecimal unitPrice, BigDecimal totalAmount,
                              PaymentMethod paymentMethod) {
        this.reservationId = reservationId;
        this.productId = productId;
        this.storeId = storeId;
        this.quantity = quantity;
        this.orderRef = orderRef;
        this.customerId = customerId;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.currency = "USD";
        this.paymentMethod = paymentMethod;
        this.confirmedAt = Instant.now();
        this.saleType = SaleType.ONLINE;
        this.priority = Priority.NORMAL;
    }

    public SaleConfirmedEvent(Reservation reservation, BigDecimal unitPrice,
                              PaymentMethod paymentMethod, String salesAgent,
                              Integer stockAfterSale) {
        this.reservationId = reservation.getId();
        this.productId = reservation.getProductId();
        this.storeId = reservation.getStoreId();
        this.quantity = reservation.getQty();
        this.orderRef = reservation.getOrderRef();
        this.customerId = reservation.getCustomerId();
        this.customerEmail = reservation.getCustomerEmail();
        this.unitPrice = unitPrice;
        this.totalAmount = unitPrice.multiply(BigDecimal.valueOf(reservation.getQty()));
        this.currency = "USD";
        this.paymentMethod = paymentMethod;
        this.salesAgent = salesAgent;
        this.stockAfterSale = stockAfterSale;
        this.confirmedAt = Instant.now();
        this.saleType = determineSaleType(reservation.getType());
        this.priority = mapPriority(reservation.getPriority());
    }

    public boolean isHighValueSale() {
        if (totalAmount == null) return false;
        return totalAmount.compareTo(BigDecimal.valueOf(1000)) > 0;
    }

    public BigDecimal getDiscountAmount() {
        if (unitPrice == null || totalAmount == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal expectedTotal = unitPrice.multiply(BigDecimal.valueOf(quantity));
        return expectedTotal.subtract(totalAmount).max(BigDecimal.ZERO);
    }


    public String getEventDescription() {
        return String.format("Sale confirmed: %d units of product %s at store %s for order %s (Amount: %s %s)",
                quantity, productId, storeId, orderRef,
                totalAmount != null ? totalAmount : "N/A", currency);
    }

    public static SaleConfirmedEvent cashSale(UUID reservationId, UUID productId, UUID storeId,
                                              Integer quantity, String orderRef, BigDecimal amount) {
        return new SaleConfirmedEvent(reservationId, productId, storeId, quantity, orderRef,
                null, amount.divide(BigDecimal.valueOf(quantity)), amount,
                PaymentMethod.CASH);
    }

    public static SaleConfirmedEvent cardSale(UUID reservationId, UUID productId, UUID storeId,
                                              Integer quantity, String orderRef, String customerId,
                                              BigDecimal amount, String paymentRef) {
        SaleConfirmedEvent event = new SaleConfirmedEvent(reservationId, productId, storeId,
                quantity, orderRef, customerId,
                amount.divide(BigDecimal.valueOf(quantity)),
                amount, PaymentMethod.CREDIT_CARD);
        event.setPaymentReference(paymentRef);
        return event;
    }

    private SaleType determineSaleType(Reservation.ReservationType reservationType) {
        return switch (reservationType) {
            case ONLINE_ORDER -> SaleType.ONLINE;
            case IN_STORE_HOLD -> SaleType.IN_STORE;
            case WHOLESALE -> SaleType.WHOLESALE;
            default -> SaleType.IN_STORE;
        };
    }

    private Priority mapPriority(Reservation.Priority reservationPriority) {
        return switch (reservationPriority) {
            case LOW -> Priority.LOW;
            case NORMAL -> Priority.NORMAL;
            case HIGH -> Priority.HIGH;
            case CRITICAL -> Priority.VIP;
        };
    }

    @Override
    public String toString() {
        return String.format("SaleConfirmedEvent{order=%s, product=%s, quantity=%d, amount=%s, customer=%s}",
                orderRef, productId, quantity, totalAmount, customerId);
    }
}