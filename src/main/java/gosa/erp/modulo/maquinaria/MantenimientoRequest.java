package gosa.erp.modulo.maquinaria;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MantenimientoRequest(

        @NotNull(message = "es obligatoria")
        LocalDate fecha,

        @NotBlank(message = "es obligatoria")
        @Size(max = 255, message = "no puede superar los 255 caracteres")
        String descripcion,

        @NotNull(message = "es obligatorio")
        @DecimalMin(value = "0.01", message = "debe ser mayor a 0")
        BigDecimal costo
) {}