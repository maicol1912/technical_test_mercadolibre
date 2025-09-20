package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.model.Transfer;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.TransferRepositoryPort;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.TransferMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.StoreEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.TransferEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ProductRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.StoreRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.TransferRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class TransferRepositoryAdapter implements TransferRepositoryPort {

    private final TransferRepository transferRepository;
    private final StoreRepository storeRepository;
    private final ProductRepository productRepository;
    private final TransferMapper transferMapper;

    @Override
    public Transfer save(Transfer transfer) {
        log.debug("Saving transfer: {}", transfer.getId());
        TransferEntity entity = transferMapper.domainToEntity(transfer);

        if (transfer.getFromStore() != null) {
            StoreEntity fromStore = storeRepository.getReferenceById(transfer.getFromStore().getId());
            entity.setFromStore(fromStore);
        }

        if (transfer.getToStore() != null) {
            StoreEntity toStore = storeRepository.getReferenceById(transfer.getToStore().getId());
            entity.setToStore(toStore);
        }

        if (transfer.getProduct() != null) {
            ProductEntity product = productRepository.getReferenceById(transfer.getProduct().getId());
            entity.setProduct(product);
        }

        TransferEntity savedEntity = transferRepository.save(entity);

        return transferMapper.entityToDomain(savedEntity);
    }

    @Override
    public Optional<Transfer> findById(UUID id) {
        return transferRepository.findById(id)
                .map(transferMapper::entityToDomain);
    }

    @Override
    public List<Transfer> findAll() {
        return transferRepository.findAll()
                .stream()
                .map(transferMapper::entityToDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Transfer> findByFilters(UUID storeId, UUID productId, Transfer.Status status) {
        TransferEntity.Status entityStatus = status != null ?
                TransferEntity.Status.valueOf(status.name()) : null;

        return transferRepository.findByFilters(storeId, productId, entityStatus)
                .stream()
                .map(transferMapper::entityToDomain)
                .collect(Collectors.toList());
    }
}
