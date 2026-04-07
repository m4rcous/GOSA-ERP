package gosa.erp.servicio.exportacion;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ExportacionRequest(

        @NotNull(message = "es obligatoria")
        LocalDate inicio,

        @NotNull(message = "es obligatoria")
        LocalDate fin
) {}
