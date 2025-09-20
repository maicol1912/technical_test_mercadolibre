package com.mercadolibre.distributed_inventory.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Slf4j
@Profile("!test")
public class DataLoader {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    @Transactional
    public void loadData() {
        log.info("Iniciando carga de datos iniciales con SQL nativo...");

        loadRoles();

        loadAdminUser();

        log.info("Carga de datos iniciales completada.");
    }

    private void loadRoles() {
        Integer roleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles", Integer.class);

        if (roleCount == 0) {
            log.info("No se encontraron roles. Insertando roles iniciales...");

            String insertAdminRole = """
                INSERT INTO public.roles (id, created_at, is_active, updated_at, description, name)
                VALUES ('cab82782-f54a-4532-aecb-d1153831e923'::uuid, 
                        '2025-09-01 00:00:00.000', 
                        true, 
                        '2025-09-01 00:00:00.000', 
                        'ADMIN', 
                        'ADMIN')
                ON CONFLICT (id) DO NOTHING
                """;

            jdbcTemplate.update(insertAdminRole);
            log.info("Rol ADMIN insertado");

            String insertEmployeeRole = """
                INSERT INTO public.roles (id, created_at, is_active, updated_at, description, name)
                VALUES ('8eb5c5c7-f423-400f-9464-7da48766b396'::uuid, 
                        '2025-09-01 00:00:00.000', 
                        true, 
                        '2025-09-01 00:00:00.000', 
                        'EMPLOYEE', 
                        'EMPLOYEE')
                ON CONFLICT (id) DO NOTHING
                """;

            jdbcTemplate.update(insertEmployeeRole);
            log.info("Rol EMPLOYEE insertado");

        } else {
            log.info("Roles ya existen en la base de datos ({}). Saltando inserción.", roleCount);
        }
    }

    private void loadAdminUser() {
        Integer userCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class);

        if (userCount == 0) {
            log.info("No se encontraron usuarios. Insertando usuario admin...");

            String insertAdminUser = """
                INSERT INTO public.users (id, created_at, is_active, updated_at, email, last_login_at, password, store_id, username, role_id)
                VALUES ('a0d7129d-353f-4299-9a6b-23b77895e1c8'::uuid,
                        NOW(),
                        true,
                        NOW(),
                        'admin@admin.com',
                        NULL,
                        '$2a$10$VO2rYo247CjSyGMBRmw8pOutCBvBPshzr81HY0bvDxcV1c3y0SKDW',
                        NULL,
                        'admin',
                        'cab82782-f54a-4532-aecb-d1153831e923'::uuid)
                ON CONFLICT (id) DO NOTHING;
                
                INSERT INTO public.users (id, created_at, is_active, updated_at, email, last_login_at, password, store_id, username, role_id)
                VALUES ('016c8380-2ca1-4149-b68f-3d6ded1d59bb'::uuid,
                        NOW(),
                        true,
                        NOW(),
                        'employee@employee.com',
                        NULL,
                        '$2a$12$F4TXsoIwJyk.LjHMD4kfseYKFrgOjgWnsZp4NSbsQCw6yawZXEgdS',
                        NULL,
                        'employee',
                        '8eb5c5c7-f423-400f-9464-7da48766b396'::uuid)
                ON CONFLICT (id) DO NOTHING
                """;

            jdbcTemplate.update(insertAdminUser);
            log.info("Usuario admin insertado con email: admin@admin.com");

        } else {
            log.info("Usuarios ya existen en la base de datos ({}). Saltando inserción.", userCount);
        }
    }
}