# Preparación de la defensa

## Recorrido de demostración

Con Docker disponible, levantar la aplicación según el README y comprobar
primero que el listado cargue. El recorrido previsto es

1. Buscar un producto con promoción activa.
2. Crear un producto de ejemplo y editar su stock.
3. Configurar una promoción con un precio menor al normal.
4. Registrar una venta y mostrar el stock restante.
5. Ejecutar `mvn test` con Docker disponible y revisar los resultados.

La autenticación y los roles siguen pendientes. No presentar un flujo de
ingreso ni una prueba 403 como funcionalidades implementadas.

## Código para explicar

- `InventarioService.vender` valida versión, promoción y stock. El descuento
  y la orden se guardan dentro de una transacción.
- `Producto.version` usa `@Version`. Un cambio simultáneo puede provocar un
  conflicto al escribir. El manejador de errores responde con 409.
- `ProductoRepository.buscar` carga la promoción mediante `join fetch`.
  La consulta de conteo permite calcular las páginas.
- Flyway aplica los scripts versionados. Hibernate valida el esquema.
- `InventarioIntegrationTest` contiene las pruebas con MySQL. Deben ejecutarse
  con Docker antes de afirmar que pasan.

## Práctica de cambio en vivo

Un ejercicio posible es cambiar el tamaño inicial de página de 10 a 15
productos en `app.js`. Revisar cómo se envía `size` al servidor, modificar
el valor, recargar la interfaz y comprobar la paginación.

Para practicar, localizar primero el código que se modifica y explicar qué
resultado se espera. Mantener el cambio separado en un commit propio.
