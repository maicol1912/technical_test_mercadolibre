# Uso de genIA para el desarrollo prueba tecnica

Durante el desarrollo de esta prueba técnica, recurrí bastante a la IA generativa para agilizar ciertas partes del proceso. Principalmente, la usé para evaluar pros y contras de diferentes arquitecturas, patrones de diseño y librerías que se ajustaran a los requerimientos del proyecto. También me sirvió mucho para generar código repetitivo, como la documentación básica y tests que seguían un patrón similar, ahorrándome tiempo en tareas repetitivas y permitiéndome enfocarme en la lógica principal.
Elegí Claude 3.5 Sonnet porque me da respuestas detalladas y es muy bueno en el codigo, y lo integré en varias etapas del desarrollo. A continuación, detallo cómo lo planteé, paso a paso, y algunos ejemplos de prompts que le hice para que me ayude.


## Etapas en el uso de la IA
Dividí el uso en tres etapas clave, para que fuera más ordenado y no me perdiera en el flujo.

1. Planificación e ideación inicial de la arquitectura <br>
Aquí definí la estructura general de la API: las entidades principales, modelos, endpoints y la lógica de negocio que necesitaba. Le pedí a la IA que me recomendara herramientas ideales basadas en los requerimientos, y terminé optando por PostgreSQL para la persistencia, Redis para caching y Resilience4j para manejo de fallos y circuit breakers.

2. Implementación de código <br>
La usé para hacer las lógicas de negocio de cada modelo (qué hacía cada uno y cómo interactuaban). Me generó el código base para esas lógicas, los endpoints necesarios y  sugerencias para mejorar los servicios que ya había hecho, asegurándome de seguir mejores prácticas.

3. Realizacion de configuraciones <br> 
La use para la ralicacion de las diferentes clases de configuracion de la aplicacion redis,resilience4j, healthcheck y demas configuraciones a lo largo de la aplicacion.

4. Creación de testing <br>
Partiendo de los controladores, servicios y modelos que ya tenía, le pedí que creara tests unitarios, de integracion y e2e. Luego, los probé yo mismo, encontré algunos errores o ineficiencias y volví a iterar con la IA para refinarlos. Al final, quedaron sólidos y cubrían bien las validaciones.

### Ejemplos de prompts que usé

- Según las necesidades de esta prueba técnica **** , ayúdame generando un documento con los principales requerimientos que el sistema debe cumplir para satisfacer las necesidades. Especifiqué detalles sobre los modelos clave, los endpoints principales (CRUD para cada uno) y casos de uso o restricciones que este debe cumplir.
- Según este documento *** de requerimientos generame las entidades Java/Spring Boot con JPA necesarias para mapear la lógica manejando los principales decoradores y relaciones entre entidades.
- Ayúdame generando la estructura de los controladores con los endpoints según este documento, que incluya el método, el nombre y un cuerpo vacío donde yo puda simplemente realizar la implementacion del controller
- Ayúdame generando los métodos necesarios de las interfaces UseCase según los requerimientos del documento. y despues creame los servicios implementando estas interfcaes para que alli pueda realizar la implementacion
- Ayúdame generando los métodos necesarios de las interfaces Repository según el documento y la implementacion del adaptador segun esa interfaz.
- A partir de este servicio que ya tengo, necesito que me crees un test unitario que testee los métodos que tiene, cumpliendo con la lógica y las validaciones. Usé Mockito para mocks y verifique los casos donde saltan excepciones de validacion tambien las cumpla correctamente.
- Ayúdame generando la estructura del docker-compose con los servicios que necesito para mi app, a partir de un Dockerfile base, más Redis, PostgreSQL y Nginx como proxy.
- Según los controllers de cada servicio con su URL y su dto de resquest generame los CURL de petición para probar desde Postman.
- A partir de este RequestDTO, ResponseDTO, modelo y entidad, generame el mapper que contenga los mapeos entre capas
- Apartir de estos controllers y estos DTOS Generame la documentación de OpenAPI que sea una documentacion clara pero no muy extensa.
- Generame la configuración de OpenAPI tanto en application.yaml como en el bean de configuración
- A partir de este application.yaml, generame otro YAML pero usando variables de entorno.
- Cómo puedo hacer los endpoints públicos sin tocar el SecurityConfig, sino con un @PublicEndpoint y aplicarlo en cada uno
- Hazme la configuración completa de Spring Security con esta entidad Usuario y Rol que tengo ****.
- Cómo puedo hacer que algunos recursos solo accedan con un rol específico, y que los empleados solo vean datos de su propia tienda, validando por storeId en la petición?
- Para el manejo de errores globales en la app, ayúdame a generar un @ControllerAdvice con las excepciones personalizadas que necesito las principales excepciones que tengo de dominio son estas ayudame generando un exception handler que me ayude a manejar esas diferentes exceptions.
- ayudame a implementar el circuitbreaker y el retry para los principales servicios mas criticos de la aplicacion que son estos  *****
- generame un readme basico con la documentacion de las tecnologias, la arquitectura del proyecto y los principales endpoints
- Créame un script de inicialización para PostgreSQL con datos de prueba para las entidades principales, como usuarios, roles y explica cómo cargarlo automáticamente con Spring Boot.
- Como puedo implementar el paginador con JPA
- Implementa un sistema de locks distribuidos usando Redis para operaciones de inventario concurrentes en Java Spring Boot, incluyendo anotaciones personalizadas y manejo de timeouts
- Crea un sistema de eventos de dominio para un sistema de inventario que permita auditabilidad y desacoplamiento entre módulos, usando el patrón Publisher-Subscriber
- Qué patrones de resiliencia como Circuit Breaker, Retry y Bulkhead son apropiados para un sistema de inventario donde la consistencia es crítica y cómo implementarlos con Resilience4j