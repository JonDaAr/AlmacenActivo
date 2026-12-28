# Paso 1 — Diseño inicial

## Estructura propuesta

```text
src/main/java/app/almacen/
  api/          controladores, solicitudes, respuestas y errores
  productos/    entidades, repositorios y lógica de inventario y promociones
  ventas/       órdenes y lógica de venta promocional
src/main/resources/
  db/migration/ V1__schema.sql y V2__seed.sql
  static/       interfaz web
src/test/java/  pruebas de integración
docs/           decisiones y contrato de la API
```

Las carpetas de código y pruebas se incorporarán en los siguientes pasos.

## Modelo de datos

El esquema está en [V1__schema.sql](../src/main/resources/db/migration/V1__schema.sql).

| Tabla | Datos principales | Relación |
| --- | --- | --- |
| productos | nombre, categoría, precio, stock y versión | Una promoción opcional |
| promociones | precio promocional y estado | Un producto |
| ordenes_promo | cantidad, precio unitario y fecha | Un producto |

La versión permitirá detectar cambios simultáneos. La venta deberá descontar
stock y registrar la orden en una sola transacción. La orden conservará el
precio aplicado aunque después cambie la promoción.

## Datos de ejemplo

[V2__seed.sql](../src/main/resources/db/migration/V2__seed.sql) incluye cuatro
productos, dos promociones activas y una inactiva. Los importes son de ejemplo.

## Contrato REST propuesto

| Método | Ruta | Resultado previsto |
| --- | --- | --- |
| GET | /api/productos | Listado paginado con filtros y orden |
| POST | /api/productos | Alta de producto, 201 |
| PUT | /api/productos/{id} | Edición con versión, 200 o 409 |
| PUT | /api/productos/{id}/promocion | Precio y estado de promoción |
| POST | /api/productos/{id}/ventas | Venta promocional, 201 o 409 |

El listado aceptará `page`, `size`, `categoria`, `enPromo`, `q` y `sort`.
Las páginas comenzarán en cero. Ejemplo de orden `sort=nombre,asc`.

Una venta recibirá cantidad y versión del producto. La edición de una
promoción recibirá precio promocional, estado y versión. Los errores usarán
timestamp, status, error, message y fieldErrors.

## Implementación del paso 3

La venta descuenta el stock y guarda la orden dentro de una transacción.
Las escrituras reciben la versión del producto para detectar datos desactualizados.
Una actualización simultánea puede producir un 409.

El listado usa `left join fetch` para cargar la promoción y una consulta
de conteo para calcular las páginas. La cantidad de consultas todavía debe
verificarse con las pruebas de integración del paso 4.

Quedan pendientes las cuentas de prueba, las pruebas de integración,
la interfaz, Compose y el manual de usuario.

## Paso 4 — Pruebas de integración

Las pruebas están en `src/test/java/app/almacen/InventarioIntegrationTest.java`.
Usan MySQL 8.4 mediante Testcontainers. La prueba de rollback agrega una
restricción temporal a la tabla de órdenes y comprueba el stock, la versión
y el número de órdenes después del fallo.

La prueba de consultas usa las estadísticas de Hibernate para contar sentencias
con uno y cincuenta productos. La prueba de ventas envía dos solicitudes con
la misma versión y espera una respuesta 201 y otra 409.

La ejecución requiere Docker. La prueba de autorización 403 permanece pendiente.
