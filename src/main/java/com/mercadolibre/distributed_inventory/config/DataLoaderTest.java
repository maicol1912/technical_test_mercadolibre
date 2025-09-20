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
@Profile("test")
public class DataLoaderTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @PostConstruct
    @Transactional
    public void loadData() {
        log.info("Iniciando carga de datos iniciales para TESTS con H2...");

        loadRoles();
        loadAdminUser();

        log.info("Carga de datos iniciales para tests completada.");
    }

    private void loadRoles() {
        Integer roleCount = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM roles", Integer.class);

        if (roleCount == 0) {
            log.info("No se encontraron roles. Insertando roles iniciales...");

            String insertAdminRole = """
                INSERT INTO roles (id, created_at, is_active, updated_at, description, name)
                VALUES ('cab82782-f54a-4532-aecb-d1153831e923', 
                        '2025-09-01 00:00:00.000', 
                        true, 
                        '2025-09-01 00:00:00.000', 
                        'ADMIN', 
                        'ADMIN')
                """;

            jdbcTemplate.update(insertAdminRole);
            log.info("Rol ADMIN insertado");

            String insertEmployeeRole = """
                INSERT INTO roles (id, created_at, is_active, updated_at, description, name)
                VALUES ('8eb5c5c7-f423-400f-9464-7da48766b396', 
                        '2025-09-01 00:00:00.000', 
                        true, 
                        '2025-09-01 00:00:00.000', 
                        'EMPLOYEE', 
                        'EMPLOYEE')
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
                    INSERT INTO users (id, created_at, is_active, updated_at, email, last_login_at, password, store_id, username, role_id)
                    VALUES ('a0d7129d-353f-4299-9a6b-23b77895e1c8',
                            CURRENT_TIMESTAMP,
                            true,
                            CURRENT_TIMESTAMP,
                            'admin@admin.com',
                            NULL,
                            '$2a$10$VO2rYo247CjSyGMBRmw8pOutCBvBPshzr81HY0bvDxcV1c3y0SKDW',
                            NULL,
                            'admin',
                            'cab82782-f54a-4532-aecb-d1153831e923');
                           \s
                            INSERT INTO users (id, created_at, is_active, updated_at, email, last_login_at, password, store_id, username, role_id)
                    VALUES ('a0d7129d-353f-4299-9a6b-23b77895e1c7',
                            CURRENT_TIMESTAMP,
                            true,
                            CURRENT_TIMESTAMP,
                            'employee@employee.com',
                            NULL,
                            '$2a$12$htoV3vzMYgQ0TS7ISP3s/.9BcAODWLhkerwVd1YDP21jJyVmdgH.u',
                            NULL,
                            'employee',
                            '8eb5c5c7-f423-400f-9464-7da48766b396')
                   \s""";

            jdbcTemplate.update(insertAdminUser);
            log.info("Usuario admin insertado con email: admin@admin.com");

        } else {
            log.info("Usuarios ya existen en la base de datos ({}). Saltando inserción.", userCount);
        }
    }
}