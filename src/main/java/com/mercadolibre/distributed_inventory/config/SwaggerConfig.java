package com.mercadolibre.distributed_inventory.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.Components;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class SwaggerConfig {

    @Value("${app.version:1.0.0}")
    private String appVersion;

    @Value("${server.port:8080}")
    private String serverPort;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Distributed Inventory Management API")
                        .version(appVersion)
                        .description("""
                                ## Sistema de Gestión de Inventario Distribuido
                                
                                Esta API proporciona funcionalidades completas para la gestión de inventario 
                                en un entorno distribuido, incluyendo:
                                
                                - **Gestión de Inventario**: Operaciones CRUD y consultas de stock
                                - **Reservas de Stock**: Sistema de reservas con TTL automático
                                - **Transferencias**: Movimiento de productos entre tiendas
                                - **Autenticación**: Sistema JWT con roles (ADMIN/EMPLOYEE)
                                - **Operaciones Concurrentes**: Manejo seguro de stock con locks distribuidos
                                
                                ### Arquitectura
                                - Clean Architecture con hexagonal design
                                - Event-driven con eventos de dominio
                                - Circuit breakers para resiliencia
                                - Cache distribuido para performance
                                
                                ### Seguridad
                                Todas las operaciones requieren autenticación JWT excepto `/api/v1/auth/**`
                                """))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort)
                                .description("Development Server")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("JWT token para autenticación. Obtener en /api/v1/auth/login")));
    }

    @Bean
    public GroupedOpenApi franchiseApi() {
        return GroupedOpenApi.builder()
                .group("Distributed Inventory Management API")
                .displayName("Distributed Inventory API")
                .pathsToMatch("/api/v1/**")
                .packagesToScan("com.mercadolibre.distributed_inventory")
                .build();
    }
}