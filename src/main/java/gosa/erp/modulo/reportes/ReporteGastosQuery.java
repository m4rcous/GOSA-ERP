package gosa.erp.modulo.reportes;

import gosa.erp.modulo.compras.CompraInsumo;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;

@Repository
public interface ReporteGastosQuery extends org.springframework.data.repository.Repository<CompraInsumo, Long> {

    @Query("SELECT COALESCE(SUM(c.total), 0) FROM CompraInsumo c WHERE c.fecha BETWEEN :inicio AND :fin")
    BigDecimal sumaGastosInsumos(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(m.costo), 0) FROM Mantenimiento m WHERE m.fecha BETWEEN :inicio AND :fin")
    BigDecimal sumaGastosMantenimiento(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query("SELECT COALESCE(SUM(p.monto), 0) FROM Pago p WHERE p.fecha BETWEEN :inicio AND :fin")
    BigDecimal sumaGastosManoObra(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);
}
