package app.almacen.productos;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "promociones")
public class Promocion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false, unique = true)
    private Producto producto;

    @Column(name = "precio_promocional", nullable = false, precision = 12, scale = 2)
    private BigDecimal precioPromocional;

    @Column(nullable = false)
    private boolean activa;

    protected Promocion() {}

    public Promocion(Producto producto, BigDecimal precioPromocional, boolean activa) {
        this.producto = producto;
        this.precioPromocional = precioPromocional;
        this.activa = activa;
    }

    public Long getId() { return id; }
    public Producto getProducto() { return producto; }
    public BigDecimal getPrecioPromocional() { return precioPromocional; }
    public boolean isActiva() { return activa; }

    public void actualizar(BigDecimal precioPromocional, boolean activa) {
        this.precioPromocional = precioPromocional;
        this.activa = activa;
    }
}
