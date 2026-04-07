package gosa.erp.modulo.maquinaria;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record MaquinariaRequest(

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String nombre,

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String tipo,

        @NotNull(message = "es obligatorio")
        EstadoMaquinaria estado,

        LocalDate fechaAdquisicion
) {}
