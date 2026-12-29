# Almacén Activo

MVP para comercios minoristas que necesitan consultar el inventario y registrar
ventas promocionales manteniendo el stock actualizado.

## Levantar la aplicación

Requisitos para esta modalidad: Docker con Compose.

```sh
docker compose up --build
```

Abrir [http://localhost:8080](http://localhost:8080). La primera ejecución
descarga las imágenes, construye la aplicación y aplica las migraciones y los
datos de ejemplo. Para detenerla, ejecutar `docker compose down`. El volumen
de MySQL conserva los datos entre ejecuciones.

La aplicación actual no incluye inicio de sesión ni roles. No debe exponerse
a Internet. Los usuarios de prueba del alcance original siguen pendientes.

## Alcance actual

- Alta y edición de productos con stock, precio y versión.
- Promociones con precio y estado.
- Venta promocional con descuento de stock y registro de orden en una transacción.
- Listado con filtros, orden y paginación.
- Interfaz web servida por Spring Boot.

Quedan para después los pagos en línea, el registro abierto, los gráficos y
las notificaciones por WhatsApp. También quedan pendientes la autenticación,
la autorización por roles y su prueba 403.

## Decisiones

Se usa Java 21, Spring Boot, Spring Data JPA, MySQL y Flyway. MySQL es el motor
de la aplicación y de las pruebas. Flyway crea el esquema y Hibernate valida
su correspondencia. La columna de versión permite detectar escrituras
concurrentes. La consulta del listado carga la promoción junto con el producto.

## Pruebas

Con JDK 21 o compatible, Maven y Docker en ejecución:

```sh
mvn test
```

Testcontainers inicia MySQL para las pruebas. En el entorno de desarrollo usado
para este avance, Maven compiló las pruebas, pero Docker no estuvo disponible
y no se verificó su ejecución contra MySQL.

## Núcleo y evidencia

| Punto del núcleo | Dónde se demuestra |
| --- | --- |
| 1. Transacción y rollback | `InventarioService.vender`, `ventaRevierteStockSiMySqlRechazaLaOrden` |
| 2. Versión y 409 | `Producto`, `dosVentasConLaMismaVersionProducenUnConflicto` |
| 3. Listado sin N+1 | `ProductoRepository.buscar`, `listadoNoAgregaConsultasPorCadaProducto` |
| 4. Validación | `ManejadorErrores`, `validacionDeProductoYPromocionUsaElMismoFormato` |
| 5. Roles y 403 | Pendiente |
| 6. Migraciones | `src/main/resources/db/migration` |
| 7. MySQL de integración | `InventarioIntegrationTest` |
| 8. Arranque | `docker-compose.yml`, `Dockerfile` |

Las pruebas de integración están escritas y compiladas. Su resultado contra
MySQL y el arranque con Compose requieren verificación con Docker.

También hay pruebas unitarias del servicio que pueden ejecutarse sin Docker
con `mvn -Dtest=InventarioServiceTest test`. Estas pruebas usan repositorios
simulados y no verifican transacciones reales.

## Manual

Consultar [MANUAL.md](MANUAL.md).

Para preparar la exposición, consultar [la guía de defensa](docs/defensa.md).

## Uso de IA

Se utilizó Codex para proponer y escribir código, documentación y pruebas, y
para ejecutar las comprobaciones disponibles. Por ejemplo, al comienzo Codex
se adelantó y generó componentes de varios pasos. Se corrigió ese avance,
se retiraron los archivos fuera de alcance y se retomó el trabajo por pasos.
