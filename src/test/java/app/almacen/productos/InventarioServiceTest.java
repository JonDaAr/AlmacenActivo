package app.almacen.productos;

import app.almacen.api.ErrorNegocio;
import app.almacen.api.InventarioDtos.Venta;
import app.almacen.ventas.OrdenPromo;
import app.almacen.ventas.OrdenRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class InventarioServiceTest {
    private ProductoRepository productos;
    private OrdenRepository ordenes;
    private InventarioService inventario;
    private Producto producto;

    @BeforeEach
    void preparar() {
        productos = mock(ProductoRepository.class);
        ordenes = mock(OrdenRepository.class);
        inventario = new InventarioService(productos, mock(PromocionRepository.class),
                ordenes, mock(EntityManager.class));
        producto = new Producto("Yerba", "Infusiones", new BigDecimal("100.00"), 5);
        ReflectionTestUtils.setField(producto, "id", 1L);
        ReflectionTestUtils.setField(producto, "version", 3L);
        ReflectionTestUtils.setField(producto, "promocion",
                new Promocion(producto, new BigDecimal("80.00"), true));
        when(productos.findById(1L)).thenReturn(Optional.of(producto));
    }

    @Test
    void ventaDescuentaStockYConservaPrecioPromocional() {
        when(ordenes.saveAndFlush(any(OrdenPromo.class))).thenAnswer(invocacion -> {
            OrdenPromo orden = invocacion.getArgument(0);
            ReflectionTestUtils.setField(orden, "id", 9L);
            return orden;
        });
        var venta = inventario.vender(1L, new Venta(2, 3L));
        assertEquals(3, producto.getStockActual());
        assertEquals(9L, venta.id());
        assertEquals(new BigDecimal("80.00"), venta.precioUnitario());
        var orden = org.mockito.ArgumentCaptor.forClass(OrdenPromo.class);
        var secuencia = inOrder(productos, ordenes);
        secuencia.verify(productos).flush();
        secuencia.verify(ordenes).saveAndFlush(orden.capture());
        assertEquals(2, orden.getValue().getCantidad());
    }

    @Test
    void versionDesactualizadaRechazaVenta() {
        ErrorNegocio error = assertThrows(ErrorNegocio.class,
                () -> inventario.vender(1L, new Venta(1, 2L)));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(5, producto.getStockActual());
        verifyNoInteractions(ordenes);
        verify(productos, never()).flush();
    }

    @Test
    void stockInsuficienteRechazaVenta() {
        ErrorNegocio error = assertThrows(ErrorNegocio.class,
                () -> inventario.vender(1L, new Venta(6, 3L)));
        assertEquals(HttpStatus.CONFLICT, error.getStatus());
        assertEquals(5, producto.getStockActual());
        verifyNoInteractions(ordenes);
    }

    @Test
    void promocionInactivaRechazaVenta() {
        producto.getPromocion().actualizar(new BigDecimal("80.00"), false);
        ErrorNegocio error = assertThrows(ErrorNegocio.class,
                () -> inventario.vender(1L, new Venta(1, 3L)));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatus());
        verifyNoInteractions(ordenes);
    }
}
