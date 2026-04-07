package gosa.erp.modulo.productos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoriaProductoRepository extends JpaRepository<CategoriaProducto, Long> {

    List<CategoriaProducto> findByProductoIdAndActivoTrueOrderByNombreAsc(Long productoId);

    boolean existsByProductoIdAndNombreIgnoreCase(Long productoId, String nombre);

    Optional<CategoriaProducto> findByIdAndActivoTrue(Long id);
}
