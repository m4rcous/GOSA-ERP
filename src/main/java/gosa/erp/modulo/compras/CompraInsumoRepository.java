package gosa.erp.modulo.compras;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CompraInsumoRepository extends JpaRepository<CompraInsumo, Long> {

    List<CompraInsumo> findAllByOrderByFechaDesc();

    Page<CompraInsumo> findAllByOrderByFechaDesc(Pageable pageable);

    List<CompraInsumo> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);
}
