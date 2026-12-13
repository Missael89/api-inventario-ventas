# inventario-ventas-api

API REST en Java para gestionar el catálogo de productos y el registro de ventas de una tienda

## Requisitos

- Java 17, Maven, MySQL 8.x.

## Ejecutar localmente

```bash
mysql -u root -p < database/01-create-database-ddl.sql
mvn clean package
mvn spring-boot:run
```

Flyway crea las tablas al iniciar. Configuración local en `application.properties`.

Swagger: http://localhost:8080/swagger-ui/index.html

## Autenticación y ejemplos

Usuario de desarrollo: `demo` / `demo123`. El token en `POST /api/auth/token` se envía en el encabezado `Authorization: Bearer <token>`.

| Recurso | Método | Endpoint | Respuesta | Headers | Body |
|---|---|---|---|---|---|
| Token | POST | `/api/auth/token` | 200 | `Content-Type: application/json` | `{"username":"demo","password":"demo123"}` |
| Crear producto | POST | `/api/productos` | 200 | `Authorization: Bearer <token>`<br>`Content-Type: application/json` | `{"nombre":"Teclado","precio":50.00,"stock":10}` |
| Listar productos | GET | `/api/productos?page=0&size=20&activo=true` | 200 | `Authorization: Bearer <token>` | — |
| Consultar producto | GET | `/api/productos/{id}` | 200 | `Authorization: Bearer <token>` | — |
| Actualizar producto | PUT | `/api/productos/{id}` | 200 | `Authorization: Bearer <token>`<br>`Content-Type: application/json` | `{"nombre":"Teclado","precio":50.00,"stock":10}` |
| Eliminar producto (lógico) | DELETE | `/api/productos/{id}` | 204 | `Authorization: Bearer <token>` | — |
| Reactivar producto | PATCH | `/api/productos/{id}/activar` | 200 | `Authorization: Bearer <token>` | — |
| Registrar venta | POST | `/api/ventas` | 200 | `Authorization: Bearer <token>`<br>`Content-Type: application/json` | `{"items":[{"productoId":1,"cantidad":2}]}` |
| Consultar venta | GET | `/api/ventas/{id}` | 200 | `Authorization: Bearer <token>` | — |
| Cantidad inválida | POST | `/api/ventas` | 400 | `Authorization: Bearer <token>`<br>`Content-Type: application/json` | `{"items":[{"productoId":1,"cantidad":0}]}` |
| Producto inexistente | GET | `/api/productos/999999` | 404 | `Authorization: Bearer <token>` | — |
| Stock insuficiente | POST | `/api/ventas` | 409 | `Authorization: Bearer <token>`<br>`Content-Type: application/json` | `{"items":[{"productoId":1,"cantidad":999999}]}` |
| Sin token | GET | `/api/productos` | 401 | — | — |

Los errores se devuelven como ProblemDetail (`status`, `title`, `detail`, y `errors` para validaciones). Los errores 500 no exponen trazas.

## Pruebas

```bash
mvn test
```

## Base de datos

- `database/01-create-database-ddl.sql`: crea base y usuario local.
- `src/main/resources/db/migration/V1__create_tables.sql`: se administra por Flyway al iniciar la app.
- `database/02-datos-dml.sql`: datos opcionales y se debe ejecutar después de inciar la app.

## Decisiones y supuestos

- Bloqueo por `PESSIMISTIC_WRITE` por ID ascendente para reducir interbloqueos. PUT, DELETE y PATCH usan el mismo bloqueo.
- El nombre mostrado en una venta es el nombre vigente del catálogo; el precio histórico sí queda almacenado, según el esquema solicitado.
- IDs autoincrementales. El orden de respuesta conserva el de la petición. Paginación por ID.

## Estructura

`controller` → `service` → `repository` → `entity`. DTOs; configuración de seguridad y Swagger en `config`.

## Repositorio

Nombre: `api-inventario-ventas`. Base de datos local: `inventario_ventas`; usuario: `inventario`.
