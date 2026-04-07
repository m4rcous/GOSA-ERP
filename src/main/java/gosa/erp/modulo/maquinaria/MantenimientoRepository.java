package gosa.erp.modulo.maquinaria;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface MantenimientoRepository extends JpaRepository<Mantenimiento, Long> {

    List<Mantenimiento> findByMaquinariaIdOrderByFechaDesc(Long maquinariaId);

    Page<Mantenimiento> findByMaquinariaIdOrderByFechaDesc(Long maquinariaId, Pageable pageable);

    List<Mantenimiento> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);
}
