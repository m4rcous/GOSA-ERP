package gosa.erp.modulo.reportes;

import gosa.erp.modulo.trabajadores.TipoTrabajador;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReporteManoObraQuery extends org.springframework.data.repository.Repository<
        gosa.erp.modulo.trabajadores.Pago, Long> {

    @Query("""
            SELECT COALESCE(SUM(p.monto), 0)
            FROM Pago p
            JOIN p.trabajador t
            WHERE p.fecha BETWEEN :inicio AND :fin
              AND t.tipo = :tipo
            """)
    BigDecimal sumaPorTipo(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin,
            @Param("tipo") TipoTrabajador tipo);

    @Query("""
            SELECT new gosa.erp.modulo.reportes.ManoObraMensualQueryRow(
                YEAR(p.fecha),
                MONTH(p.fecha),
                t.tipo,
                COALESCE(SUM(p.monto), 0)
            )
            FROM Pago p
            JOIN p.trabajador t
            WHERE p.fecha BETWEEN :inicio AND :fin
            GROUP BY YEAR(p.fecha), MONTH(p.fecha), t.tipo
            ORDER BY YEAR(p.fecha), MONTH(p.fecha), t.tipo
            """)
    List<ManoObraMensualQueryRow> detallesMensuales(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}