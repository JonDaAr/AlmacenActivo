# Almacén Activo

MVP para comercios minoristas que necesitan consultar su inventario y vender
productos con promociones sin perder el registro del stock.

## Estado

Paso 3. Se incorporaron los endpoints de inventario, promociones y ventas,
la transacción de venta y el listado paginado con carga de promoción.
El contrato REST propuesto está en [docs/plan-inicial.md](docs/plan-inicial.md).
La autenticación y autorización del alcance original siguen pendientes.
La API todavía no está preparada para desplegarse públicamente.

## Compilación

Con Maven y un JDK compatible con Java 21, ejecutar `mvn test`.
Las pruebas de integración requieren Docker en ejecución. Testcontainers inicia
un MySQL 8.4 independiente y aplica las migraciones de Flyway.

## Pruebas del paso 4

| Caso | Prueba en `InventarioIntegrationTest` |
| --- | --- |
| Rollback | `ventaRevierteStockSiMySqlRechazaLaOrden` |
| Concurrencia y 409 | `dosVentasConLaMismaVersionProducenUnConflicto` |
| Consultas con 1 y 50 productos | `listadoNoAgregaConsultasPorCadaProducto` |
| Errores por campo | `validacionDeProductoYPromocionUsaElMismoFormato` |

La prueba de autorización 403 sigue pendiente porque la autenticación y los
roles aún no están implementados.

## Tecnologías previstas

Java, Spring Boot, Spring Data JPA, MySQL y Flyway. La interfaz será web y
se servirá desde la aplicación.

## Fuera del MVP

Pagos en línea, registro abierto, gráficos y notificaciones por WhatsApp.
