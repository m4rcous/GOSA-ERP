package gosa.erp.modulo.maquinaria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record MantenimientoResponse(
        Long id,
        LocalDate fecha,
        Long maquinariaId,
        String maquinariaNombre,
        String descripcion,
        BigDecimal costo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static MantenimientoResponse from(Mantenimiento m) {
        return new MantenimientoResponse(
                m.getId(), m.getFecha(),
                m.getMaquinaria().getId(), m.getMaquinaria().getNombre(),
                m.getDescripcion(), m.getCosto(),
                m.getCreatedAt(), m.getUpdatedAt()
        );
    }
}
