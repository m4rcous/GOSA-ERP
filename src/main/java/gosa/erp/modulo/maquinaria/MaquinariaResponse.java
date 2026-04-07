package gosa.erp.modulo.maquinaria;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record MaquinariaResponse(
        Long id,
        String nombre,
        String tipo,
        EstadoMaquinaria estado,
        LocalDate fechaAdquisicion,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MaquinariaResponse from(Maquinaria m) {
        return new MaquinariaResponse(
                m.getId(), m.getNombre(), m.getTipo(),
                m.getEstado(), m.getFechaAdquisicion(),
                m.getCreatedAt(), m.getUpdatedAt()
        );
    }
}