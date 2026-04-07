package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record ReporteRentabilidadDTO(
        BigDecimal ingresosTotales,
        BigDecimal gastosTotales,
        BigDecimal gananciaNeta,
        BigDecimal gastosInsumos,
        BigDecimal gastosMantenimiento,
        BigDecimal gastosManoObra
) {}
