package gosa.erp.modulo.ventas;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

public record VentaRequest(

        @NotNull(message = "es obligatorio")
        Long productoId,

        @NotNull(message = "es obligatorio")
        TipoVenta tipoVenta,

        @NotNull(message = "es obligatoria")
        @PastOrPresent(message = "no puede ser una fecha futura")
        LocalDate fecha,

        @Size(max = 500, message = "no puede superar los 500 caracteres")
        String observaciones,

        @NotEmpty(message = "debe tener al menos un detalle")
        @Valid
        List<DetalleVentaRequest> detalles
) {}
