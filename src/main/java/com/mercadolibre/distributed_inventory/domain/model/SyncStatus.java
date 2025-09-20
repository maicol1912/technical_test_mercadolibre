package com.mercadolibre.distributed_inventory.domain.model;

public enum SyncStatus {
    SYNCED, PENDING_SYNC, SYNC_FAILED, CONFLICT
}