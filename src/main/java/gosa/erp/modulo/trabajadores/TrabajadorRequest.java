package gosa.erp.modulo.trabajadores;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TrabajadorRequest(

        @NotBlank(message = "es obligatorio")
        @Size(max = 150, message = "no puede superar los 150 caracteres")
        String nombre,

        @Size(max = 20, message = "no puede superar los 20 caracteres")
        String telefono,

        @NotNull(message = "es obligatorio")
        TipoTrabajador tipo,

        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String rol,

        // Aplica principalmente a FIJO
        LocalDate fechaIngreso
) {}