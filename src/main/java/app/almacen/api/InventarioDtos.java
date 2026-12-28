package app.almacen.api;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public final class InventarioDtos {
    private InventarioDtos() {}

    public record AltaProducto(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Size(max = 80) String categoria,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal precio,
            @NotNull @Min(0) Integer stockActual) {}

    public record EdicionProducto(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Size(max = 80) String categoria,
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal precio,
            @NotNull @Min(0) Integer stockActual,
            @NotNull Long version) {}

    public record EdicionPromocion(
            @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal precioPromocional,
            @NotNull Boolean activa, @NotNull Long version) {}

    public record Venta(@NotNull @Min(1) Integer cantidad, @NotNull Long version) {}
    public record PromocionVista(BigDecimal precioPromocional, boolean activa) {}
    public record ProductoVista(Long id, String nombre, String categoria, BigDecimal precio,
                                int stockActual, Long version, PromocionVista promocion) {}
    public record VentaVista(Long id, Long productoId, int cantidad, BigDecimal precioUnitario,
                             Instant creadaEn) {}
    public record Pagina<T>(List<T> content, int page, int size, long totalElements, int totalPages) {}
}
