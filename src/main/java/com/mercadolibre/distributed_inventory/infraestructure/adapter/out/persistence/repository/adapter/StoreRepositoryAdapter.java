package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.adapter;

import com.mercadolibre.distributed_inventory.domain.exception.NotFoundException;
import com.mercadolibre.distributed_inventory.domain.model.Product;
import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.domain.port.out.ProductRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.port.out.StoreRepositoryPort;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageRequest;
import com.mercadolibre.distributed_inventory.domain.valueobject.PageResponse;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.ProductMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper.StoreMapper;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.CategoryEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.ProductEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.StoreEntity;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.CategoryRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.ProductRepository;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class StoreRepositoryAdapter implements StoreRepositoryPort {

    private final StoreRepository storeRepository;
    private final StoreMapper storeMapper;

    @Override
    public PageResponse<Store> findAll(PageRequest pageRequest) {
        Pageable pageable = org.springframework.data.domain.PageRequest.of(
                pageRequest.getPage(),
                pageRequest.getSize()
        );

        Page<StoreEntity> categoryPage = this.storeRepository.findAll(pageable);

        List<Store> stores = categoryPage.getContent()
                .stream()
                .map(this.storeMapper::entityToDomain)
                .toList();

        return new PageResponse<Store>(
                stores,
            categoryPage.getTotalElements(),
            categoryPage.getTotalPages(),
            categoryPage.getNumber(),
            categoryPage.getSize()
        );
    }

    @Override
    public Optional<Store> findById(UUID id) {
        Optional<StoreEntity> product = this.storeRepository.findById(id);

        return product.map(this.storeMapper::entityToDomain);
    }

    @Override
    public Store save(Store store) {
        StoreEntity storeEntity = storeMapper.domainToEntity(store);

        StoreEntity savedEntity = storeRepository.save(storeEntity);

        return storeMapper.entityToDomain(savedEntity);
    }

    @Override
    public Store update(UUID id, Store store) {
        StoreEntity existingEntity = storeRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("product",id.toString()));

        existingEntity.setName(store.getName());
        existingEntity.setAddress(store.getAddress());
        existingEntity.setCode(store.getCode());
        return this.storeMapper.entityToDomain(
                this.storeRepository.save(existingEntity)
        );
    }

    @Override
    public void delete(UUID id) {
        this.storeRepository.deleteById(id);
    }

    @Override
    public Optional<Store> findByCode(String name) {
        Optional<StoreEntity> store = this.storeRepository.findByCode(name);
        return store.map(this.storeMapper::entityToDomain);
    }
}
