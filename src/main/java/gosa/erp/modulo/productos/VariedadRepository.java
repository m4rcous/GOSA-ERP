package gosa.erp.modulo.productos;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VariedadRepository extends JpaRepository<Variedad, Long> {

    List<Variedad> findByProductoIdAndActivoTrueOrderByNombreAsc(Long productoId);

    boolean existsByProductoIdAndNombreIgnoreCase(Long productoId, String nombre);
}
