package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record VentasPorProductoDTO(
        String productoNombre,
        BigDecimal totalKg,
        BigDecimal ingresoTotal
) {}