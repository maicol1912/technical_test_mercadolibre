package com.mercadolibre.distributed_inventory.infraestructure.adapter.in.mapper;

import com.mercadolibre.distributed_inventory.domain.model.Transfer;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.in.dto.response.TransferResponseDTO;
import com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity.TransferEntity;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@AllArgsConstructor
public class TransferMapper {

    private final StoreMapper storeMapper;
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    public TransferResponseDTO domainToResponse(Transfer transfer) {
        if (transfer == null) return null;

        TransferResponseDTO response = new TransferResponseDTO();
        response.setId(transfer.getId());
        response.setFromStore(storeMapper.domainToResponse(transfer.getFromStore()));
        response.setToStore(storeMapper.domainToResponse(transfer.getToStore()));
        response.setProduct(productMapper.domainToResponse(transfer.getProduct()));
        response.setQuantity(transfer.getQty());
        response.setStatus(transfer.getStatus() != null ? transfer.getStatus().name() : null);
        response.setRequestedBy(transfer.getRequestedBy());
        response.setApprovedBy(transfer.getApprovedBy());
        response.setRequestedAt(transfer.getRequestedAt());
        response.setStartedAt(transfer.getStartedAt());
        response.setCompletedAt(transfer.getCompletedAt());
        return response;
    }

    public Transfer entityToDomain(TransferEntity entity) {
        if (entity == null) return null;

        return Transfer.builder()
                .id(entity.getId())
                .fromStore(storeMapper.entityToDomain(entity.getFromStore()))
                .toStore(storeMapper.entityToDomain(entity.getToStore()))
                .product(productMapper.entityToDomain(entity.getProduct()))
                .qty(entity.getQty())
                .status(entity.getStatus() != null ?
                        Transfer.Status.valueOf(entity.getStatus().name()) : null)
                .requestedBy(entity.getRequestedBy())
                .approvedBy(entity.getApprovedBy())
                .requestedAt(entity.getRequestedAt())
                .startedAt(entity.getStartedAt())
                .completedAt(entity.getCompletedAt())
                .build();
    }

    public TransferEntity domainToEntity(Transfer transfer) {
        if (transfer == null) return null;

        TransferEntity entity = new TransferEntity();
        entity.setId(transfer.getId());
        entity.setQty(transfer.getQty());
        entity.setStatus(transfer.getStatus() != null ?
                TransferEntity.Status.valueOf(transfer.getStatus().name()) : null);
        entity.setRequestedBy(transfer.getRequestedBy());
        entity.setApprovedBy(transfer.getApprovedBy());
        entity.setRequestedAt(transfer.getRequestedAt());
        entity.setStartedAt(transfer.getStartedAt());
        entity.setCompletedAt(transfer.getCompletedAt());
        return entity;
    }
}