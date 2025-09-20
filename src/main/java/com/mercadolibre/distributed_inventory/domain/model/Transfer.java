package com.mercadolibre.distributed_inventory.domain.model;

import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Data
@Builder
public class Transfer {
    private UUID id;
    private Store fromStore;
    private Store toStore;
    private Product product;
    private Integer qty;
    private Status status;
    private String requestedBy;
    private String approvedBy;
    private LocalDateTime requestedAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    public enum Status {
        PENDING, IN_TRANSIT, COMPLETED, FAILED
    }

    public boolean canStart() {
        return this.status == Status.PENDING;
    }

    public boolean canComplete() {
        return this.status == Status.IN_TRANSIT;
    }

    public boolean canFail() {
        return this.status == Status.PENDING || this.status == Status.IN_TRANSIT;
    }

    public void start(String actor) {
        if (!canStart()) {
            throw new IllegalStateException("Transfer cannot be started from status: " + this.status);
        }
        this.status = Status.IN_TRANSIT;
        this.startedAt = LocalDateTime.now();
    }

    public void complete(String actor) {
        if (!canComplete()) {
            log.info("ENTRE ACAAAAA");
            throw new IllegalStateException("Transfer cannot be completed from status: " + this.status);
        }
        this.status = Status.COMPLETED;
        this.completedAt = LocalDateTime.now();
    }

    public void fail(String actor) {
        if (!canFail()) {
            throw new IllegalStateException("Transfer cannot be failed from status: " + this.status);
        }
        this.status = Status.FAILED;
    }
}
