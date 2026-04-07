package gosa.erp.modulo.reportes;

import gosa.erp.modulo.ventas.Venta;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReporteVentasQuery extends org.springframework.data.repository.Repository<Venta, String> {

    @Query("""
            SELECT COALESCE(SUM(d.subtotal), 0)
            FROM DetalleVenta d
            JOIN d.venta v
            WHERE v.fecha BETWEEN :inicio AND :fin
            """)
    BigDecimal sumaTotalVentas(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);

    @Query("""
        SELECT new gosa.erp.modulo.reportes.VentasPorProductoDTO(
            p.nombre,
            COALESCE(SUM(
                CASE
                    WHEN d.presentacion IS NULL THEN d.kg
                    WHEN d.presentacion IS NOT NULL AND pr.gramaje IS NOT NULL
                        THEN d.cantidad * pr.gramaje / 1000.0
                    ELSE 0
                END
            ), 0),
            COALESCE(SUM(d.subtotal), 0)
        )
        FROM DetalleVenta d
        JOIN d.venta v
        JOIN v.producto p
        LEFT JOIN d.presentacion pr
        WHERE v.fecha BETWEEN :inicio AND :fin
        GROUP BY p.nombre
        ORDER BY SUM(d.subtotal) DESC
        """)
    List<VentasPorProductoDTO> ventasPorProducto(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);

    @Query("""
            SELECT new gosa.erp.modulo.reportes.EvolucionMensualDTO(
                YEAR(v.fecha),
                MONTH(v.fecha),
                COALESCE(SUM(d.subtotal), 0)
            )
            FROM Venta v
            JOIN v.detalles d
            WHERE v.fecha BETWEEN :inicio AND :fin
            GROUP BY YEAR(v.fecha), MONTH(v.fecha)
            ORDER BY YEAR(v.fecha), MONTH(v.fecha)
            """)
    List<EvolucionMensualDTO> evolucionMensual(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);

    @Query("""
            SELECT new gosa.erp.modulo.reportes.PrecioPromedioKgDTO(
                p.nombre,
                COALESCE(SUM(d.subtotal) / NULLIF(SUM(d.kg), 0), 0)
            )
            FROM Venta v
            JOIN v.producto p
            JOIN v.detalles d
            WHERE v.fecha BETWEEN :inicio AND :fin
              AND d.presentacion IS NULL
            GROUP BY p.nombre
            ORDER BY p.nombre
            """)
    List<PrecioPromedioKgDTO> precioPromedioKg(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}
