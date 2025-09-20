package com.mercadolibre.distributed_inventory.domain.port.out;


import com.mercadolibre.distributed_inventory.domain.model.Transfer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepositoryPort {
    Transfer save(Transfer transfer);
    Optional<Transfer> findById(UUID id);
    List<Transfer> findAll();
    List<Transfer> findByFilters(UUID storeId, UUID productId, Transfer.Status status);
}
