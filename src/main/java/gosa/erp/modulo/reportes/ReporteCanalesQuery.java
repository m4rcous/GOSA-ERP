package gosa.erp.modulo.reportes;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReporteCanalesQuery extends org.springframework.data.repository.Repository<
        gosa.erp.modulo.ventas.DetalleVenta, Long> {

    @Query("""
            SELECT COALESCE(SUM(d.kg), 0)
            FROM DetalleVenta d JOIN d.venta v
            WHERE v.fecha BETWEEN :inicio AND :fin
              AND d.presentacion IS NULL
            """)
    BigDecimal totalKgGranel(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("""
            SELECT COALESCE(SUM(d.subtotal), 0)
            FROM DetalleVenta d JOIN d.venta v
            WHERE v.fecha BETWEEN :inicio AND :fin
              AND d.presentacion IS NULL
              AND d.comercializacion = 'MAYORISTA'
            """)
    BigDecimal ingresoGranelMayorista(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("""
            SELECT COALESCE(SUM(d.subtotal), 0)
            FROM DetalleVenta d JOIN d.venta v
            WHERE v.fecha BETWEEN :inicio AND :fin
              AND d.presentacion IS NULL
              AND d.comercializacion = 'MINORISTA'
            """)
    BigDecimal ingresoGranelMinorista(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("""
            SELECT new gosa.erp.modulo.reportes.CanalPresentacionQueryRow(
                p.nombre,
                p.gramaje,
                COALESCE(SUM(d.cantidad), 0),
                COALESCE(SUM(CASE WHEN d.comercializacion = 'MAYORISTA' THEN d.subtotal ELSE 0 END), 0),
                COALESCE(SUM(CASE WHEN d.comercializacion = 'MINORISTA' THEN d.subtotal ELSE 0 END), 0)
            )
            FROM DetalleVenta d
            JOIN d.venta v
            JOIN d.presentacion p
            WHERE v.fecha BETWEEN :inicio AND :fin
            GROUP BY p.nombre, p.gramaje
            ORDER BY SUM(d.subtotal) DESC
            """)
    List<CanalPresentacionQueryRow> detallesPorPresentacion(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}
