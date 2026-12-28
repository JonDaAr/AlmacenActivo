package app.almacen;

import app.almacen.api.InventarioDtos.Venta;
import app.almacen.productos.*;
import app.almacen.ventas.OrdenRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.SessionFactory;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class InventarioIntegrationTest {
    @Container
    static final MySQLContainer<?> MYSQL = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("almacen_test");

    @DynamicPropertySource
    static void conectar(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", MYSQL::getJdbcUrl);
        registry.add("spring.datasource.username", MYSQL::getUsername);
        registry.add("spring.datasource.password", MYSQL::getPassword);
        registry.add("spring.jpa.properties.hibernate.generate_statistics", () -> true);
    }

    @Autowired ProductoRepository productos;
    @Autowired PromocionRepository promociones;
    @Autowired OrdenRepository ordenes;
    @Autowired InventarioService inventario;
    @Autowired JdbcTemplate jdbc;
    @Autowired EntityManagerFactory emf;
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    private Producto productoConPromo(String nombre, int stock) {
        Producto p = productos.saveAndFlush(new Producto(nombre, "Pruebas", new BigDecimal("100.00"), stock));
        promociones.saveAndFlush(new Promocion(p, new BigDecimal("80.00"), true));
        return p;
    }

    @Test
    void ventaRevierteStockSiMySqlRechazaLaOrden() {
        Producto p = productoConPromo("Rollback", 1000);
        long antes = ordenes.count();
        // La restricción de prueba fuerza un fallo real al insertar la orden,
        // después del flush del descuento de stock.
        jdbc.execute("ALTER TABLE ordenes_promo ADD CONSTRAINT ck_test_cantidad CHECK (cantidad <> 777)");
        try {
            assertThrows(DataIntegrityViolationException.class,
                    () -> inventario.vender(p.getId(), new Venta(777, p.getVersion())));
            Producto posterior = productos.findById(p.getId()).orElseThrow();
            assertEquals(1000, posterior.getStockActual());
            assertEquals(p.getVersion(), posterior.getVersion());
            assertEquals(antes, ordenes.count());
        } finally {
            jdbc.execute("ALTER TABLE ordenes_promo DROP CHECK ck_test_cantidad");
        }
    }

    private int venderEnHttp(long id, long version) throws Exception {
        return mvc.perform(post("/api/productos/{id}/ventas", id)
                .contentType(APPLICATION_JSON)
                .content("{\"cantidad\":1,\"version\":" + version + "}"))
                .andReturn().getResponse().getStatus();
    }

    @Test
    void dosVentasConLaMismaVersionProducenUnConflicto() throws Exception {
        Producto p = productoConPromo("Concurrente", 10);
        CountDownLatch inicio = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Integer> venta = () -> {
                inicio.await(10, TimeUnit.SECONDS);
                return venderEnHttp(p.getId(), p.getVersion());
            };
            Future<Integer> primera = pool.submit(venta);
            Future<Integer> segunda = pool.submit(venta);
            inicio.countDown();
            int a = primera.get(30, TimeUnit.SECONDS);
            int b = segunda.get(30, TimeUnit.SECONDS);
            assertEquals(201, Math.min(a, b));
            assertEquals(409, Math.max(a, b));
            assertEquals(9, productos.findById(p.getId()).orElseThrow().getStockActual());
            assertEquals(1, jdbc.queryForObject(
                    "SELECT COUNT(*) FROM ordenes_promo WHERE producto_id = ?", Integer.class, p.getId()));
        } finally {
            pool.shutdownNow();
        }
    }

    private long contarSql(String q) throws Exception {
        var stats = emf.unwrap(SessionFactory.class).getStatistics();
        stats.clear();
        String body = mvc.perform(get("/api/productos").param("categoria", "Conteo")
                .param("q", q).param("enPromo", "true").param("size", "100")
                .param("sort", "nombre,asc"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode page = json.readTree(body);
        assertEquals(q.equals("conteo-01") ? 1 : 50, page.get("content").size());
        return stats.getPrepareStatementCount();
    }

    @Test
    void listadoNoAgregaConsultasPorCadaProducto() throws Exception {
        var lote = new ArrayList<Producto>();
        for (int i = 1; i <= 50; i++) {
            lote.add(new Producto(String.format("conteo-%02d", i), "Conteo", new BigDecimal("100.00"), 10));
        }
        var guardados = productos.saveAllAndFlush(lote);
        promociones.saveAllAndFlush(guardados.stream()
                .map(p -> new Promocion(p, new BigDecimal("80.00"), true)).toList());
        long uno = contarSql("conteo-01");
        long cincuenta = contarSql("conteo-");
        assertTrue(uno >= 1 && uno <= 2, "SQL con un registro: " + uno);
        assertEquals(uno, cincuenta, "La cantidad de sentencias debe ser constante");
    }

    @Test
    void validacionDeProductoYPromocionUsaElMismoFormato() throws Exception {
        mvc.perform(post("/api/productos").contentType(APPLICATION_JSON)
                .content("{\"nombre\":\"\",\"categoria\":\"Almacén\",\"precio\":-1,\"stockActual\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.fieldErrors.nombre").isArray())
                .andExpect(jsonPath("$.fieldErrors.precio").isArray());
        mvc.perform(put("/api/productos/1/promocion").contentType(APPLICATION_JSON)
                .content("{\"precioPromocional\":-1,\"activa\":true,\"version\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.fieldErrors.precioPromocional").isArray());
    }
}
