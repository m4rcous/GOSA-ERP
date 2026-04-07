package gosa.erp.modulo.reportes;

import java.math.BigDecimal;

public record PrecioPromedioKgDTO(
        String productoNombre,
        BigDecimal precioPromedioKg
) {}
