package app.almacen.productos;

import app.almacen.api.ErrorNegocio;
import app.almacen.api.InventarioDtos.*;
import app.almacen.ventas.OrdenPromo;
import app.almacen.ventas.OrdenRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class InventarioService {
    private final ProductoRepository productos;
    private final PromocionRepository promociones;
    private final OrdenRepository ordenes;
    private final EntityManager em;

    public InventarioService(ProductoRepository productos, PromocionRepository promociones,
                             OrdenRepository ordenes, EntityManager em) {
        this.productos = productos;
        this.promociones = promociones;
        this.ordenes = ordenes;
        this.em = em;
    }

    private Producto obtener(long id) {
        return productos.findById(id).orElseThrow(() ->
                new ErrorNegocio(HttpStatus.NOT_FOUND, "Producto inexistente."));
    }

    private void comprobarVersion(Producto producto, Long version) {
        if (!producto.getVersion().equals(version)) {
            throw new ErrorNegocio(HttpStatus.CONFLICT, "El producto cambió. Recargá los datos.");
        }
    }

    private ProductoVista vista(Producto p) {
        Promocion promo = p.getPromocion();
        return new ProductoVista(p.getId(), p.getNombre(), p.getCategoria(), p.getPrecio(),
                p.getStockActual(), p.getVersion(), promo == null ? null :
                new PromocionVista(promo.getPrecioPromocional(), promo.isActiva()));
    }

    @Transactional(readOnly = true)
    public Pagina<ProductoVista> listar(String categoria, String q, Boolean enPromo, Pageable pageable) {
        Page<Producto> pagina = productos.buscar(categoria, q, enPromo, pageable);
        return new Pagina<>(pagina.getContent().stream().map(this::vista).toList(),
                pagina.getNumber(), pagina.getSize(), pagina.getTotalElements(), pagina.getTotalPages());
    }

    @Transactional
    public ProductoVista crear(AltaProducto d) {
        Producto p = new Producto(d.nombre(), d.categoria(), d.precio(), d.stockActual());
        return vista(productos.saveAndFlush(p));
    }

    @Transactional
    public ProductoVista editar(long id, EdicionProducto d) {
        Producto p = obtener(id);
        comprobarVersion(p, d.version());
        Promocion promo = p.getPromocion();
        if (promo != null && promo.isActiva() && promo.getPrecioPromocional().compareTo(d.precio()) >= 0) {
            throw new ErrorNegocio(HttpStatus.BAD_REQUEST, "El precio normal debe superar al promocional activo.");
        }
        p.cambiarDatos(d.nombre(), d.categoria(), d.precio());
        p.cambiarStock(d.stockActual());
        productos.flush();
        return vista(p);
    }

    @Transactional
    public void guardarPromocion(long id, EdicionPromocion d) {
        Producto p = obtener(id);
        comprobarVersion(p, d.version());
        if (d.precioPromocional().compareTo(p.getPrecio()) >= 0) {
            throw new ErrorNegocio(HttpStatus.BAD_REQUEST, "El precio promocional debe ser menor al normal.");
        }
        // La versión del producto también cambia al modificar su promoción.
        em.lock(p, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        Promocion promo = p.getPromocion();
        if (promo == null) {
            promociones.save(new Promocion(p, d.precioPromocional(), d.activa()));
        } else {
            promo.actualizar(d.precioPromocional(), d.activa());
        }
        em.flush();
    }

    @Transactional
    public VentaVista vender(long id, Venta d) {
        Producto p = obtener(id);
        comprobarVersion(p, d.version());
        Promocion promo = p.getPromocion();
        if (promo == null || !promo.isActiva()) {
            throw new ErrorNegocio(HttpStatus.BAD_REQUEST, "No hay una promoción activa.");
        }
        if (p.getStockActual() < d.cantidad()) {
            throw new ErrorNegocio(HttpStatus.CONFLICT, "Stock insuficiente.");
        }
        p.cambiarStock(p.getStockActual() - d.cantidad());
        productos.flush();
        OrdenPromo orden = ordenes.saveAndFlush(new OrdenPromo(p, d.cantidad(),
                promo.getPrecioPromocional(), Instant.now()));
        return new VentaVista(orden.getId(), p.getId(), orden.getCantidad(),
                orden.getPrecioUnitario(), orden.getCreadaEn());
    }
}
