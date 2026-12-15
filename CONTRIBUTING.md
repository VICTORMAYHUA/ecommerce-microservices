# Guía de contribución

## Flujo de trabajo

1. Crea una rama desde `main` con un nombre descriptivo:
   - `feature/descuento-por-cupon`
   - `fix/validacion-stock-negativo`
   - `docs/actualizar-endpoints`
2. Haz commits pequeños siguiendo [Conventional Commits](https://www.conventionalcommits.org/es/):
   - `feat(order-service): permitir cancelar una orden`
   - `fix(product-service): impedir stock negativo al actualizar`
   - `test(auth-service): cubrir inicio de sesión con usuario deshabilitado`
   - `docs: documentar el flujo de refresh token`
3. Ejecuta `mvn verify` antes de abrir el Pull Request.
4. Abre el Pull Request hacia `main`. GitHub Actions debe quedar en verde.

## Reglas de código

- **Nombres descriptivos siempre.** Prohibido usar nombres de una letra o abreviaturas (`e`, `x`, `i`, `q`, `tmp`, `obj`, `T`):

  ```java
  // Incorrecto
  catch (Exception e) { ... }
  products.stream().map(p -> p.getName());

  // Correcto
  catch (Exception unexpectedException) { ... }
  products.stream().map(product -> product.getName());
  ```

- **Inyección por constructor** (con `@RequiredArgsConstructor`), nunca `@Autowired` en campos.
- **Un controlador no contiene lógica de negocio**: solo recibe la petición, llama al servicio y devuelve la respuesta.
- **Las reglas de negocio viven en el dominio** (por ejemplo `Product.decreaseStock`), no en el controlador.
- **La capa de aplicación depende de interfaces** (`ProductCatalogPort`, `AccessTokenGenerator`), no de librerías concretas.
- **Las entidades nunca salen por la API**: siempre se convierten a un DTO de respuesta con su mapper.
- **Cada excepción de dominio tiene su manejador** en el `GlobalExceptionHandler` del servicio.
- **Nunca subas secretos.** Las claves van en variables de entorno y en `.env`, que está en `.gitignore`.

## Pruebas

- Toda lógica nueva en la capa de aplicación o de dominio lleva prueba unitaria.
- El nombre de la prueba describe el comportamiento: `shouldRejectLoginWhenPasswordDoesNotMatch`.
