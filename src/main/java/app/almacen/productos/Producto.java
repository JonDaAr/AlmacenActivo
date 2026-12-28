package app.almacen.productos;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 80)
    private String categoria;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_actual", nullable = false)
    private int stockActual;

    @Version
    private Long version;

    @OneToOne(mappedBy = "producto", fetch = FetchType.LAZY)
    private Promocion promocion;

    protected Producto() {}

    public Producto(String nombre, String categoria, BigDecimal precio, int stockActual) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
        this.stockActual = stockActual;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCategoria() { return categoria; }
    public BigDecimal getPrecio() { return precio; }
    public int getStockActual() { return stockActual; }
    public Long getVersion() { return version; }
    public Promocion getPromocion() { return promocion; }

    public void cambiarDatos(String nombre, String categoria, BigDecimal precio) {
        this.nombre = nombre;
        this.categoria = categoria;
        this.precio = precio;
    }

    public void cambiarStock(int stockActual) { this.stockActual = stockActual; }
}
