package gosa.erp.modulo.trabajadores;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface PagoRepository extends JpaRepository<Pago, Long> {

    List<Pago> findAllByOrderByFechaDesc();

    Page<Pago> findAllByOrderByFechaDesc(Pageable pageable);

    List<Pago> findByTrabajadorIdOrderByFechaDesc(Long trabajadorId);

    Page<Pago> findByTrabajadorIdOrderByFechaDesc(Long trabajadorId, Pageable pageable);

    List<Pago> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);
}
