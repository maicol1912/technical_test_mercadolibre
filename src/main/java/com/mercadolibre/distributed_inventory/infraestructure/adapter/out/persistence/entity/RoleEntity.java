package com.mercadolibre.distributed_inventory.infraestructure.adapter.out.persistence.entity;

import com.mercadolibre.distributed_inventory.shared.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;


@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "roles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class RoleEntity extends AuditableEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, length = 50)
    private RoleNameEntity name;

    @Column(name = "description")
    private String description;

    public enum RoleNameEntity {
        ADMIN,
        EMPLOYEE
    }
}
