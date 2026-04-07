package gosa.erp.modulo.reportes;

import java.math.BigDecimal;


public record GastosPorCategoriaDTO(
        String categoria,
        BigDecimal total
) {}
