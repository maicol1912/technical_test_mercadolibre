# Sistema de Gestión de Inventario Distribuido
## Introducción
Este proyecto implementa una solución moderna para la gestión de inventario en un entorno distribuido, diseñada para resolver los problemas de consistencia, latencia y escalabilidad presentes en sistemas tradicionales de retail. La arquitectura propuesta optimiza las operaciones de inventario priorizando la consistencia de datos mediante el uso de locks distribuidos y patrones de resiliencia.

## Arquitectura del Sistema
### Visión General
El sistema utiliza Arquitectura Hexagonal (Ports and Adapters) combinada con Domain-Driven Design (DDD) para lograr una separación clara de responsabilidades y facilitar el mantenimiento y testing.

```
┌─────────────────────────────────────────────────────────────┐
│                    INFRASTRUCTURE LAYER                     │
├─────────────────────────────────────────────────────────────┤
│  Controllers │  Security │  Persistence │  Events │  Cache  │
│     (REST)   │   (JWT)   │ (PostgreSQL) │ (Async) │ (Redis) │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                         │
├─────────────────────────────────────────────────────────────┤
│           Services │ Use Cases │ DTOs │ Mappers              │
│    (Business Logic Implementation)                          │
└─────────────────────────────────────────────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                            │
├─────────────────────────────────────────────────────────────┤
│  Entities │ Value Objects │ Domain Events │ Exceptions      │
│           (Core Business Rules)                             │
└─────────────────────────────────────────────────────────────┘
```

## Decisiones Arquitectónicas Clave

### 1. **Redis para Cache y Locks Distribuidos**

**¿Por qué Redis?**
- **Performance**: Cache L1 para consultas frecuentes de disponibilidad (TTL: 30s)
- **Concurrencia**: Implementación de locks distribuidos para operaciones críticas
- **Escalabilidad**: Soporte nativo para clustering y alta disponibilidad

### 2. **Locks Distribuidos (@DistributedLock)**

**Porque Usé DistributedLock?**:
- **Consistencia**: Previene condiciones de carrera en operaciones concurrentes
- **Atomicidad**: Garantiza que las operaciones de inventario sean atómicas
- **Prevención de Overselling**: Evita vender más stock del disponible

### 3. **Resilience4j para Tolerancia a Fallos**

**Porque Usé Resilience4j?**:
- **Disponibilidad**: El sistema continúa operando ante fallos parciales
- **Degradación Gradual**: Fallbacks que mantienen funcionalidad básica
- **Autorecuperación**: Circuit breakers que se autoabren/cierran

### 4. **Arquitectura Hexagonal con DDD**

**Porque Usé Arquitectura Hexagonal con DDD**:

#### Separación de Capas
- **Domain**: Lógica de negocio pura, sin dependencias externas
- **Application**: Casos de uso y orquestación de servicios
- **Infrastructure**: Adaptadores para BD, cache, eventos, etc.

### 5. Priorización: Consistencia > Disponibilidad

En este dominio de negocio (inventario retail), se priorizó la **consistencia** sobre la disponibilidad para evitar:
- Overselling (vender más stock del disponible)
- Inconsistencias en transferencias entre tiendas
- Estados corruptos en reservas

Esta decisión se refleja en:
- Uso de locks distribuidos en operaciones críticas
- Transacciones ACID para operaciones de inventario
- Validaciones estrictas antes de confirmar operaciones

### 6. Event-Driven Architecture

Los eventos de dominio permiten:
- Desacoplamiento entre módulos
- Auditabilía completa de operaciones
- Posible integración futura con sistemas externos
- Implementación de CQRS en el futuro


### Módulos del Sistema

#### 1. **Gestión de Inventario** (`InventoryService`)
- **Responsabilidad**: Operaciones CRUD de stock, ajustes y reabastecimiento
- **Características**: Locks distribuidos, validación de consistencia, eventos de dominio
- **Patrones**: Command/Query separation, Event sourcing básico

#### 2. **Sistema de Reservas** (`ReservationService`)
- **Responsabilidad**: Reserva temporal de stock para órdenes
- **Características**: TTL automático, validación de disponibilidad, confirmación de ventas
- **Patrones**: Saga pattern para transacciones distribuidas

#### 3. **Transferencias entre Tiendas** (`TransferService`)
- **Responsabilidad**: Movimiento de inventario entre ubicaciones
- **Características**: Estados de transferencia, validación de stock origen/destino
- **Patrones**: State machine, Compensating actions

#### 4. **Autenticación y Autorización** (`AuthenticationService`, `UserService`)
- **Responsabilidad**: Manejo de usuarios, roles y permisos por tienda
- **Características**: JWT tokens, RBAC, validación de acceso por tienda
- **Patrones**: Bearer token authentication, Role-based access control

#### 5. **Catálogo de Productos** (`ProductService`, `CategoryService`, `StoreService`)
- **Responsabilidad**: Gestión de productos, categorías y tiendas
- **Características**: Relaciones maestro-detalle, validaciones de negocio
- **Patrones**: Repository pattern, Domain entities

## API Endpoints Principales

### Autenticación
```http
POST /api/v1/auth/login
POST /api/v1/auth/refresh
```

### Operaciones de Inventario
```http
GET  /api/v1/inventory/availability?productId={id}&storeId={id}
GET  /api/v1/inventory/store/{storeId}
POST /api/v1/inventory-operations/adjust-stock
POST /api/v1/inventory-operations/restock
```

### Reservas de Stock
```http
POST /api/v1/reservations/reserve-stock
POST /api/v1/reservations/release-stock
POST /api/v1/reservations/confirm-stock
```

### Transferencias
```http
POST /api/v1/transfers
GET  /api/v1/transfers?storeId={id}&status={status}
PUT  /api/v1/transfers/{id}/start
PUT  /api/v1/transfers/{id}/complete
```

### Gestión de Catálogo
```http
GET  /api/products
POST /api/products
GET  /api/categories
POST /api/categories
GET  /api/stores
POST /api/stores
```

## Stack Tecnológico

### Backend
- **Framework**: Spring Boot 3.x
- **Lenguaje**: Java 17+
- **Base de Datos**: PostgreSQL 15+
- **Cache/Locks**: Redis 7+
- **Seguridad**: Spring Security + JWT
- **Resiliencia**: Resilience4j
- **Testing**: JUnit 5, Mockito, TestContainers
- **Documentación**: OpenAPI 3 (Swagger)

### Arquitectura y Patrones
- **Arquitectura Hexagonal** - Separación clara de capas
- **Event Sourcing Parcial** - Solo para eventos críticos de inventario
- **Circuit Breaker** - Resilience4j para tolerancia a fallos

### Acceder a la documentación
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health Check: http://localhost:8080/actuator/health


## Usuarios por Defecto

| Usuario | Password | Rol | Descripción |
|---------|----------|-----|-------------|
| admin | admin | ADMIN | Acceso completo al sistema |
| employee | employee | EMPLOYEE | Acceso limitado por tienda |
