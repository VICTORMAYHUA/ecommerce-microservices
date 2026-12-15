# E-commerce Microservices

![CI](../../actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-brightgreen)
![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2023.0-blue)
![JWT](https://img.shields.io/badge/Auth-JWT-black)

Backend de microservicios en **Java 21 + Spring Boot 3 + Spring Cloud**, con arquitectura en capas (N capas), principios **SOLID**, nombres descriptivos y seguridad con **JWT** a través de un **API Gateway**.

## Documentación

| Documento | Contenido |
|---|---|
| [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) | Decisiones de diseño y por qué se tomaron |
| [CONTRIBUTING.md](CONTRIBUTING.md) | Flujo de ramas, commits y reglas de código |
| [docs/postman](docs/postman/ecommerce-microservices.postman_collection.json) | Colección de Postman lista para importar (guarda el token sola) |

## Arquitectura

```mermaid
flowchart LR
    Cliente([Cliente / Postman]) -->|HTTP + JWT| Gateway[api-gateway :8080<br/>valida JWT]
    Gateway -->|lb://| Auth[auth-service :8081<br/>emite JWT]
    Gateway -->|lb://| Product[product-service :8082]
    Gateway -->|lb://| Order[order-service :8083]
    Order -->|Feign + JWT reenviado| Product
    Auth --- AuthDB[(auth_database)]
    Product --- ProductDB[(product_database)]
    Order --- OrderDB[(order_database)]
    Gateway -.registro.-> Eureka[discovery-server :8761]
    Auth -.registro.-> Eureka
    Product -.registro.-> Eureka
    Order -.registro.-> Eureka
```

| Módulo | Puerto | Responsabilidad |
|---|---|---|
| `security-commons` | — | Librería compartida: validación de JWT, filtro de seguridad, formato de error y manejo de errores común |
| `discovery-server` | 8761 | Registro de servicios (Eureka) |
| `api-gateway` | 8080 | Único punto de entrada. Enruta y rechaza con 401 las peticiones sin JWT válido |
| `auth-service` | 8081 | Registro, inicio de sesión, emisión de JWT y perfil del usuario |
| `product-service` | 8082 | Catálogo de productos y control de stock |
| `order-service` | 8083 | Órdenes de compra; consulta y descuenta stock en `product-service` |

## Flujo JWT

1. El cliente llama a `POST /api/auth/login` (ruta pública) y recibe un `accessToken` firmado con HMAC-SHA256.
2. En cada petición envía `Authorization: Bearer <token>` al gateway.
3. El **gateway** valida firma, vigencia y emisor. Si el token falla responde `401` sin tocar ningún microservicio.
4. Cada **microservicio vuelve a validar el token** (defensa en profundidad) y aplica sus reglas de rol (`USER`, `ADMIN`).
5. `order-service` reenvía el mismo token a `product-service` cuando lo llama por Feign.

La clave se comparte por la variable de entorno `JWT_SECRET_KEY` y **nunca** se guarda en el repositorio.

## Capas de cada microservicio

```
com.ecommerce.<servicio>
├── presentation        → controladores REST y manejo de errores HTTP
│   ├── controller
│   └── advice
├── application         → casos de uso (no depende de HTTP ni de Spring Security)
│   ├── dto/request
│   ├── dto/response
│   ├── mapper
│   ├── port            → interfaces hacia el exterior (generador de tokens, catálogo de productos)
│   └── service         → interfaces de servicio
│       └── implementation
├── domain              → entidades con sus reglas de negocio y excepciones de dominio
│   ├── model
│   └── exception
└── infrastructure      → detalles técnicos: JPA, Feign, JJWT, configuración de seguridad
    ├── persistence
    ├── client
    ├── security
    └── configuration
```

Cada capa solo depende de la capa interna: la presentación llama a la aplicación, la aplicación usa el dominio y define puertos que la infraestructura implementa.

## Cómo se aplica SOLID

| Principio | Dónde se ve |
|---|---|
| **S** — Responsabilidad única | `PublicPathMatcher` solo compara rutas; `BearerTokenExtractor` solo extrae el token; los mappers solo convierten objetos; cada controlador solo traduce HTTP. |
| **O** — Abierto/cerrado | `BaseRestExceptionHandler` resuelve los errores técnicos y cada servicio lo **extiende** con sus excepciones de dominio sin modificarlo. |
| **L** — Sustitución de Liskov | Cualquier implementación de `JwtTokenValidator`, `AccessTokenGenerator` o `ProductCatalogPort` puede reemplazar a otra; las pruebas usan dobles de prueba en su lugar. |
| **I** — Segregación de interfaces | En `product-service` hay tres interfaces: `ProductQueryService` (lectura), `ProductCommandService` (escritura) y `ProductStockService` (inventario). |
| **D** — Inversión de dependencias | `PurchaseOrderServiceImplementation` depende de `ProductCatalogPort`, no de Feign. `AuthenticationServiceImplementation` depende de `AccessTokenGenerator`, no de JJWT. Toda inyección es por constructor. |

## Convenciones de nombres

- Nada de nombres de una letra ni abreviaturas: `productIdentifier` en lugar de `id` en parámetros, `authenticationException` en lugar de `e`, `fieldError -> ...` en lugar de `f -> ...`, `ContentType` en lugar de `T` en genéricos.
- Las clases dicen lo que hacen: `JwtAuthenticationGlobalFilter`, `AdministratorAccountInitializer`, `AuthorizationHeaderPropagationInterceptor`.
- Las implementaciones terminan en `Implementation` (no `Impl`).
- Las pruebas describen el comportamiento: `shouldNotDecreaseAnyStockWhenOneProductIsUnavailable`.
- La única excepción es `id` como nombre de la columna clave de las entidades JPA, que es el estándar de JPA.

## Requisitos

- Java 21
- Maven 3.9+
- Docker y Docker Compose (para levantar todo junto)

## Levantar el proyecto con Docker

```bash
cp .env.example .env
# Edita .env y reemplaza JWT_SECRET_KEY con la salida de:
openssl rand -base64 48

docker compose up --build
```

Eureka queda en http://localhost:8761 y el gateway en http://localhost:8080.

## Levantar en local (sin Docker para los servicios)

```bash
docker compose up -d postgres
export JWT_SECRET_KEY="$(openssl rand -base64 48)"
export ADMIN_PASSWORD="AdminSeguro123"

mvn clean install
mvn -pl discovery-server spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl api-gateway spring-boot:run
```

Cada comando `spring-boot:run` va en su propia terminal, con las mismas variables de entorno.

## Probar la API (todo pasa por el gateway en el puerto 8080)

```bash
# 1. Registrar un cliente
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"maria.lopez","email":"maria@correo.com","password":"ClaveSegura123"}'

# 2. Iniciar sesión como administrador y guardar el token
ADMIN_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"<ADMIN_PASSWORD>"}' | jq -r .accessToken)

# 3. Crear un producto (solo ADMIN)
curl -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $ADMIN_TOKEN" -H "Content-Type: application/json" \
  -d '{"name":"Teclado mecánico","description":"Switches rojos","unitPrice":199.90,"stockQuantity":25}'

# 4. Iniciar sesión como cliente
USER_TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"maria.lopez","password":"ClaveSegura123"}' | jq -r .accessToken)

# 5. Crear una orden
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer $USER_TOKEN" -H "Content-Type: application/json" \
  -d '{"items":[{"productIdentifier":1,"quantity":2}]}'
```

### Endpoints

| Método | Ruta | Acceso |
|---|---|---|
| POST | `/api/auth/register` | Público |
| POST | `/api/auth/login` | Público |
| GET | `/api/users/me` | Autenticado |
| GET | `/api/products?name=&page=&size=` | Autenticado |
| GET | `/api/products/{productIdentifier}` | Autenticado |
| POST | `/api/products` | ADMIN |
| PUT | `/api/products/{productIdentifier}` | ADMIN |
| DELETE | `/api/products/{productIdentifier}` | ADMIN (desactivación lógica) |
| PATCH | `/api/products/{productIdentifier}/stock/decrease` | Autenticado (lo usa `order-service`) |
| POST | `/api/orders` | Autenticado |
| GET | `/api/orders/mine` | Autenticado |
| GET | `/api/orders/{purchaseOrderIdentifier}` | Dueño de la orden o ADMIN |

### Formato de error

Todos los servicios responden los errores con el mismo formato:

```json
{
  "timestamp": "2026-12-15T05:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "Stock insuficiente para el producto 1: disponible 0, solicitado 2",
  "path": "/api/products/1/stock/decrease",
  "validationErrors": []
}
```

## Pruebas

```bash
mvn verify
```

Incluye pruebas unitarias con JUnit 5, Mockito y AssertJ para la validación de JWT, el registro e inicio de sesión, el descuento de stock y la creación de órdenes. GitHub Actions las ejecuta en cada push (`.github/workflows/ci.yml`).

## Próximas mejoras sugeridas

- **Saga / eventos** (Kafka o RabbitMQ) para compensar el stock si falla el guardado de una orden después de descontarlo.
- **Refresh tokens** y revocación de tokens.
- **Token de servicio a servicio** (client credentials) para que solo `order-service` pueda descontar stock.
- **Flyway** para migraciones de base de datos en lugar de `ddl-auto: update`.
- **Resilience4j** (circuit breaker y reintentos) en la llamada Feign.
- **OpenAPI / Swagger** para documentar los endpoints.
- **Testcontainers** para pruebas de integración con PostgreSQL real.
