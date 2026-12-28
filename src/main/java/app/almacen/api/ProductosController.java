package app.almacen.api;

import app.almacen.api.InventarioDtos.*;
import app.almacen.productos.InventarioService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Set;

@RestController
@RequestMapping("/api/productos")
public class ProductosController {
    private static final Set<String> CAMPOS_ORDEN = Set.of("id", "nombre", "categoria", "precio", "stockActual");
    private final InventarioService inventario;

    public ProductosController(InventarioService inventario) {
        this.inventario = inventario;
    }

    @GetMapping
    public Pagina<ProductoVista> listar(@RequestParam(required = false) String categoria,
            @RequestParam(required = false) String q, @RequestParam(required = false) Boolean enPromo,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "nombre,asc") String sort) {
        String[] partes = sort.split(",", -1);
        if (page < 0 || size < 1 || size > 100 || partes.length > 2 || !CAMPOS_ORDEN.contains(partes[0])
                || (partes.length == 2 && !Set.of("asc", "desc").contains(partes[1]))) {
            throw new ErrorNegocio(HttpStatus.BAD_REQUEST, "Paginación u orden inválido.");
        }
        Sort.Direction direccion = partes.length == 2 && partes[1].equals("desc")
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort orden = Sort.by(direccion, partes[0]).and(Sort.by("id"));
        return inventario.listar(categoria, q, enPromo, PageRequest.of(page, size, orden));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoVista crear(@Valid @RequestBody AltaProducto d) { return inventario.crear(d); }

    @PutMapping("/{id}")
    public ProductoVista editar(@PathVariable long id, @Valid @RequestBody EdicionProducto d) {
        return inventario.editar(id, d);
    }

    @PutMapping("/{id}/promocion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void promocion(@PathVariable long id, @Valid @RequestBody EdicionPromocion d) {
        inventario.guardarPromocion(id, d);
    }

    @PostMapping("/{id}/ventas")
    @ResponseStatus(HttpStatus.CREATED)
    public VentaVista vender(@PathVariable long id, @Valid @RequestBody Venta d) {
        return inventario.vender(id, d);
    }
}
