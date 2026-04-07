package gosa.erp.modulo.ventas;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record DetalleVentaRequest(

        @NotNull(message = "es obligatorio")
        Long categoriaId,

        Long variedadId,

        Long presentacionId,

        @NotNull(message = "es obligatoria")
        Comercializacion comercializacion,

        @DecimalMin(value = "0.001", message = "debe ser mayor a 0")
        BigDecimal kg,

        @DecimalMin(value = "1", message = "debe ser al menos 1 unidad")
        BigDecimal cantidad,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor a 0")
        BigDecimal precioUnitario
) {}
