package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record ReporteMaquinariaQueryRow(
        Long maquinariaId,
        String maquinaNombre,
        String tipo,
        String estado,
        Long totalMantenimientos,
        BigDecimal costoTotal,
        BigDecimal costoPromedio
) {}