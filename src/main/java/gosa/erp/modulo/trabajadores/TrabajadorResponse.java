package gosa.erp.modulo.trabajadores;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TrabajadorResponse(
        Long id,
        String nombre,
        String telefono,
        TipoTrabajador tipo,
        String rol,
        LocalDate fechaIngreso,
        Boolean activo,
        LocalDateTime createdAt
) {
    static TrabajadorResponse from(Trabajador t) {
        return new TrabajadorResponse(
                t.getId(),
                t.getNombre(),
                t.getTelefono(),
                t.getTipo(),
                t.getRol(),
                t.getFechaIngreso(),
                t.getActivo(),
                t.getCreatedAt()
        );
    }
}
