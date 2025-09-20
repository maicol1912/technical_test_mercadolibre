package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.Transfer;

import java.util.List;
import java.util.UUID;

public interface TransferUseCase {
    Transfer createTransfer(UUID fromStoreId, UUID toStoreId, UUID productId, Integer quantity, String requestedBy);
    List<Transfer> getAllTransfers(UUID storeId, UUID productId, Transfer.Status status);
    Transfer getTransferById(UUID transferId);
    Transfer startTransfer(UUID transferId, String actor);
    Transfer completeTransfer(UUID transferId, String actor);
    Transfer failTransfer(UUID transferId, String actor);
}
