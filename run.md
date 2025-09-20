# Instrucciones para ejecutar la aplicación

Este documento explica cómo configurar y ejecutar la aplicación utilizando el archivo `docker-compose.yml` y el `Dockerfile` proporcionados en el archivo `.zip`.

## Prerrequisitos

Antes de comenzar, asegúrate de tener instalado lo siguiente:

- **Docker**: Necesario para construir y ejecutar los contenedores.
- **Docker Compose**: Para orquestar los servicios definidos en el archivo `docker-compose.yml`.
- Un archivo `.env` con las variables de entorno necesarias (explicado a continuación).

## Pasos para ejecutar la aplicación

### 1. Construir y ejecutar los contenedores

Desde el directorio raíz del proyecto, ejecuta el siguiente comando para construir las imágenes y levantar los servicios:

```bash
docker-compose --env-file .env up --build -d
```

- La opción `--build` asegura que la imagen de la aplicación se construya desde el `Dockerfile`.
- La opción `-d` ejecuta los contenedores en modo detached (en segundo plano).

### 4. Verificar que los servicios estén corriendo

Para confirmar que los contenedores están en ejecución, usa:

```bash
docker-compose ps
```

Deberías ver los servicios `postgres`, `redis`, `distributed-inventory-api` y `nginx` con el estado `Up`.

### 5. Acceder a la aplicación

La aplicación estará disponible a través del proxy de Nginx en las siguientes URLs:

- **HTTP**: `http://localhost/api/v1/health`

Puedes verificar el estado de la aplicación ejecutando:

```bash
curl http://localhost/api/v1/health
```

Si todo está configurado correctamente, deberías recibir una respuesta que indique que la aplicación está saludable.

### 6. Monitoreo y logs

Para inspeccionar los logs de los servicios, usa:

```bash
docker-compose logs <nombre_del_servicio>
```

Por ejemplo, para los logs de la aplicación:

```bash
docker-compose logs distributed-inventory-api
```

### 7. Detener los servicios

Para detener y eliminar los contenedores, ejecuta:

```bash
docker-compose down
```

Si también deseas eliminar los volúmenes (datos de Postgres y Redis), usa:

```bash
docker-compose down -v
```