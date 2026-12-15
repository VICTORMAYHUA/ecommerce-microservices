# Decisiones de arquitectura

Este documento explica **por qué** el proyecto está construido así.

## 1. Microservicios con una base de datos por servicio

Cada servicio (`auth`, `product`, `order`) tiene su propia base de datos. Ninguno lee las tablas de otro:
si `order-service` necesita un producto, lo pide por HTTP a `product-service`. Así cada servicio puede
cambiar su modelo de datos o desplegarse sin afectar a los demás.

## 2. API Gateway como único punto de entrada

El cliente solo conoce `http://localhost:8080`. El gateway:

- enruta por prefijo (`/api/auth`, `/api/products`, `/api/orders`) usando los nombres registrados en Eureka (`lb://product-service`);
- valida el JWT antes de reenviar la petición, de modo que el tráfico sin token nunca llega a los servicios;
- deja pasar sin token solo las rutas listadas en `gateway.security.public-paths`.

## 3. JWT firmado con clave simétrica (HMAC-SHA256)

- `auth-service` es el **único** que firma tokens (`JjwtAccessTokenGenerator`).
- El gateway y los servicios solo **validan** (`JjwtTokenValidator` en `security-commons`).
- El token lleva: `sub` (usuario), `userId`, `roles`, `iss` (emisor), `iat`, `exp` y `jti`.
- La clave llega por la variable `JWT_SECRET_KEY`; si falta o tiene menos de 256 bits, el servicio no arranca.

> Mejora futura: pasar a firma asimétrica (RS256) para que solo `auth-service` tenga la clave privada
> y los demás validen con la clave pública publicada en un endpoint JWKS.

## 4. Validación en el gateway **y** en cada servicio

Validar solo en el gateway dejaría expuestos los servicios si alguien los alcanza directamente dentro de la red.
Por eso cada servicio aplica su propia cadena de Spring Security con el mismo filtro (`JwtAuthenticationFilter`)
y sus reglas de rol. A esto se le llama *defensa en profundidad*.

## 5. Arquitectura en capas con puertos

| Capa | Conoce a | No conoce a |
|---|---|---|
| `presentation` | `application` | JPA, Feign, JJWT |
| `application` | `domain`, puertos (interfaces) | HTTP, Spring Security, Feign, JJWT |
| `domain` | nada externo | — |
| `infrastructure` | implementa los puertos | — |

Ejemplo: `PurchaseOrderServiceImplementation` usa `ProductCatalogPort`. La implementación real es
`ProductCatalogFeignAdapter`, pero en las pruebas se reemplaza por un mock sin levantar ningún servidor.

## 6. Reglas de negocio dentro de las entidades

`Product.decreaseStock()` valida la cantidad y lanza `InsufficientStockException`. `PurchaseOrder.addItem()`
recalcula el total. Así la regla está en un solo lugar y no puede saltarse desde otro servicio o controlador.

## 7. Concurrencia en el stock

`Product` usa `@Version` (bloqueo optimista). Si dos órdenes descuentan el mismo producto al mismo tiempo,
una de ellas recibe `409 Conflict` en vez de dejar el stock en un valor incorrecto.

## 8. Consistencia entre servicios

Al crear una orden, `order-service`:

1. agrupa los productos repetidos;
2. **verifica todos** los productos y su stock antes de tocar nada;
3. descuenta el stock de cada uno;
4. guarda la orden.

Si falla el paso 4 después del 3, el stock queda descontado. Para un entorno productivo se recomienda
un patrón **Saga** con eventos (Kafka o RabbitMQ) que devuelva el stock cuando una orden falla.

## 9. Formato de error único

Todos los servicios devuelven `ApiErrorResponse` (`timestamp`, `status`, `error`, `message`, `path`, `validationErrors`).
Los errores técnicos comunes los resuelve `BaseRestExceptionHandler`; cada servicio solo agrega sus excepciones de dominio.
