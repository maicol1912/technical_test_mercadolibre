package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity;

import com.mercadolibre.distributed_inventory.shared.audit.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "stores")
@NoArgsConstructor
@AllArgsConstructor
@Data
@SuperBuilder
public class StoreEntity extends AuditableEntity {

    @Column(name="code", nullable = false, unique = true)
    private String code;

    @Column(name = "name")
    private String name;

    @Column(name = "address")
    private String address;
}
