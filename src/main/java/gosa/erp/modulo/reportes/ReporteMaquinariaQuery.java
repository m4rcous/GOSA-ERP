package gosa.erp.modulo.reportes;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReporteMaquinariaQuery extends org.springframework.data.repository.Repository<
        gosa.erp.modulo.maquinaria.Mantenimiento, Long> {

    @Query("""
            SELECT
                mq.id,
                mq.nombre,
                mq.tipo,
                mq.estado,
                COUNT(m.id),
                COALESCE(SUM(m.costo), 0),
                COALESCE(AVG(m.costo), 0)
            FROM Mantenimiento m
            JOIN m.maquinaria mq
            WHERE m.fecha BETWEEN :inicio AND :fin
            GROUP BY mq.id, mq.nombre, mq.tipo, mq.estado
            ORDER BY SUM(m.costo) DESC
            """)
    List<Object[]> gastoPorMaquinaria(
            @Param("inicio") LocalDate inicio,
            @Param("fin") LocalDate fin);
}