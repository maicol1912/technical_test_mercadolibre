package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Store;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.request.StoreRequestDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.StoreResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.StoreEntity;
import org.springframework.stereotype.Component;

@Component
public class StoreMapper {
    public Store entityToDomain(StoreEntity entity) {
        return Store.builder()
                .id(entity.getId())
                .code(entity.getCode())
                .name(entity.getName())
                .address(entity.getAddress())
                .build();
    }

    public StoreEntity domainToEntity(Store domain) {
        return StoreEntity.builder()
                .id(domain.getId())
                .code(domain.getCode())
                .name(domain.getName())
                .address(domain.getAddress())
                .build();
    }

    public Store dtoToDomain(StoreRequestDTO dto) {
        return Store.builder()
                .code(dto.getCode())
                .name(dto.getName())
                .address(dto.getAddress())
                .build();
    }

    public StoreResponseDTO domainToResponse(Store store) {
        return StoreResponseDTO.builder()
                .id(store.getId())
                .code(store.getCode())
                .name(store.getName())
                .address(store.getAddress())
                .build();
    }
}
