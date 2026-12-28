# Manual de usuario · Almacén Activo

## Para qué sirve

Permite consultar productos del comercio, actualizar precios y stock, preparar
promociones y registrar ventas que descuentan unidades.

## Entrar

1. Iniciá la aplicación con el comando indicado en el README.
2. Abrí [http://localhost:8080](http://localhost:8080).
3. La pantalla inicial muestra el inventario. Esta versión todavía no tiene
   pantalla de ingreso ni cuentas de usuario.

## Consultar productos

1. Escribí parte del nombre en **Buscar** o la categoría exacta en **Categoría**.
2. Elegí el estado de promoción y el orden si lo necesitás.
3. Pulsá **Aplicar**.
4. Usá **Anterior** y **Siguiente** para recorrer las páginas.

## Agregar o editar un producto

1. Pulsá **Nuevo producto** para crear uno.
2. Completá nombre, categoría, precio normal y stock.
3. Pulsá **Guardar**.
4. Para cambiar un producto existente, pulsá **Editar** en su fila, modificá
   los datos y guardá.

## Preparar una promoción

1. En la fila del producto, pulsá **Promoción**.
2. Ingresá un precio menor al precio normal.
3. Elegí **Activa** o **Inactiva** y guardá.

## Registrar una venta

1. Buscá un producto con promoción activa y stock disponible.
2. Pulsá **Vender**.
3. Indicá la cantidad y pulsá **Confirmar venta**.
4. El aviso muestra el número de orden y la fila se actualiza con el stock restante.

## Errores comunes

- **El producto cambió**. Cerrá el formulario, actualizá el listado y repetí la
  operación con los datos actuales.
- **Stock insuficiente**. Revisá la cantidad disponible y vendé menos unidades.
- **Precio promocional inválido**. Ingresá un importe positivo menor al precio normal.
- **No se pudo completar la solicitud**. Comprobá que la aplicación esté en
  ejecución y volvé a cargar la página.

## Capturas

Pendientes de obtener con la aplicación y MySQL en ejecución. El entorno usado
para este avance no dispone de Docker, por lo que todavía no hay capturas
verificadas de la aplicación funcionando.
