package com.mercadolibre.distributed_inventory.domain.port.in;

import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;

import java.util.List;
import java.util.UUID;

public interface StoreUseCase {
    Store createStore(Store store);
    PageResponse<Store> listStores(PageRequest pageRequest);
    Store getStore(UUID id);
    Store updateStore(UUID id, Store updated);
    void deleteStore(UUID id);
}
