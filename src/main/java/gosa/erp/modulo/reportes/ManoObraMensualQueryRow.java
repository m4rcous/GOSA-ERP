package gosa.erp.modulo.reportes;

import gosa.erp.modulo.trabajadores.TipoTrabajador;

import java.math.BigDecimal;

public record ManoObraMensualQueryRow(
        Integer anio,
        Integer mes,
        TipoTrabajador tipo,
        BigDecimal monto
) {}
