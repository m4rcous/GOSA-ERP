package gosa.erp.modulo.ventas;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findAllByOrderByFechaDesc();

    @EntityGraph(attributePaths = {"producto"})
    Page<Venta> findAllByOrderByFechaDesc(Pageable pageable);

    @EntityGraph(attributePaths = {
            "producto",
            "detalles", "detalles.categoria",
            "detalles.variedad", "detalles.presentacion"})
    @Query("SELECT v FROM Venta v WHERE v.id = :id")
    Optional<Venta> findByIdCompleto(@Param("id") Long id);

    List<Venta> findByFechaBetweenOrderByFechaDesc(LocalDate inicio, LocalDate fin);
}
