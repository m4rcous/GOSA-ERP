package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record CanalPresentacionQueryRow(
        String presentacionNombre,
        Integer gramaje,
        BigDecimal totalUnidades,
        BigDecimal ingresoMayorista,
        BigDecimal ingresoMinorista
) {}