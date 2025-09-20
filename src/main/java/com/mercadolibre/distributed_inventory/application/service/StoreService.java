package com.mercadolibre.distributed_inventory.application.service;

import com.mercadolibre.distributed_inventory.domain.exception.AlreadyExistsException;
import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.port.in.StoreUseCase;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
@Slf4j
public class StoreService implements StoreUseCase {
    private final StoreRepositoryPort storeRepositoryPort;

    @Transactional
    @Override
    public Store createStore(Store store) {
        if(storeRepositoryPort.findByCode(store.getCode()).isPresent()){
            throw new AlreadyExistsException("store",store.getName());
        }
        Store storeSaved = storeRepositoryPort.save(store);
        log.info("store created successfully with id: {}", storeSaved.getId());
        return storeSaved;
    }

    @Override
    public PageResponse<Store> listStores(PageRequest pageRequest) {
        log.debug("Listing stores with page: {}, size: {}", pageRequest.getPage(), pageRequest.getSize());

        PageResponse<Store> stores = storeRepositoryPort.findAll(pageRequest);
        log.debug("Found {} products", stores.getTotalElements());

        return stores;
    }

    @Override
    public Store getStore(UUID id) {
        log.debug("Getting store with id: {}", id);

        return storeRepositoryPort.findById(id)
                .orElseThrow(() -> new NotFoundException("store",id.toString()));
    }

    @Override
    @Transactional
    public Store updateStore(UUID id, Store updated) {
        log.debug("Updating store with id: {}", id);

        if (storeRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("store",id.toString());
        }

        storeRepositoryPort.findById(id)
                .ifPresent(existing -> {
                    boolean nameChanged = !existing.getName().equals(updated.getName());
                    boolean codeChanged = !existing.getCode().equals(updated.getCode());
                    boolean addressChanged = !existing.getAddress().equals(updated.getAddress());

                    if (nameChanged || codeChanged || addressChanged) {
                        storeRepositoryPort.findByCode(updated.getCode())
                                .filter(p -> !p.getId().equals(id))
                                .ifPresent(p -> {
                                    throw new AlreadyExistsException("store", "CODE already in use");
                                });
                    }
                });

        Store storeUpdated = storeRepositoryPort.update(id, updated);
        log.info("Product updated successfully with id: {}", id);

        return storeUpdated;
    }

    @Override
    @Transactional
    public void deleteStore(UUID id) {
        log.debug("Deleting store with id: {}", id);
        if (storeRepositoryPort.findById(id).isEmpty()) {
            throw new NotFoundException("store", id.toString());
        }

        storeRepositoryPort.delete(id);
        log.info("store deleted successfully with id: {}", id);
    }
}
