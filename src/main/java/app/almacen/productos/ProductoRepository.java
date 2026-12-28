package app.almacen.productos;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Query(value = """
        select p from Producto p left join fetch p.promocion pr
        where (:categoria is null or p.categoria = :categoria)
          and (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')))
          and (:enPromo is null or (:enPromo = true and pr.activa = true)
               or (:enPromo = false and (pr.id is null or pr.activa = false)))
        """, countQuery = """
        select count(p) from Producto p left join p.promocion pr
        where (:categoria is null or p.categoria = :categoria)
          and (:q is null or lower(p.nombre) like lower(concat('%', :q, '%')))
          and (:enPromo is null or (:enPromo = true and pr.activa = true)
               or (:enPromo = false and (pr.id is null or pr.activa = false)))
        """)
    Page<Producto> buscar(@Param("categoria") String categoria, @Param("q") String q,
                          @Param("enPromo") Boolean enPromo, Pageable pageable);
}
