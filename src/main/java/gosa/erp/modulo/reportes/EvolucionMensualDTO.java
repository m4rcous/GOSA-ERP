package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record EvolucionMensualDTO(
        int anio,
        int mes,
        BigDecimal ingresoTotal
) {}