# Almacén Activo

MVP para comercios minoristas que necesitan consultar su inventario y vender
productos con promociones sin perder el registro del stock.

## Estado

Paso 2 en curso. Ya están definidos el esquema inicial, los datos de ejemplo,
las entidades JPA, sus repositorios y el manejador global de errores.
El contrato REST propuesto está en [docs/plan-inicial.md](docs/plan-inicial.md).
Todavía faltan los servicios y controladores. La autenticación y autorización
del alcance original quedan pendientes.

## Compilación

Con Maven y un JDK compatible con Java 21, ejecutar `mvn test`.
Por ahora este comando comprueba la compilación. Las pruebas de integración
se incorporarán en el Paso 4.

## Tecnologías previstas

Java, Spring Boot, Spring Data JPA, MySQL y Flyway. La interfaz será web y
se servirá desde la aplicación.

## Fuera del MVP

Pagos en línea, registro abierto, gráficos y notificaciones por WhatsApp.
