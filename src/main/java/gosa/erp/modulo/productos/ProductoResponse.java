package gosa.erp.modulo.productos;

import java.time.LocalDateTime;

public record ProductoResponse(
        Long id,
        String nombre,
        Boolean activo,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    static ProductoResponse from(Producto p) {
        return new ProductoResponse(
                p.getId(),
                p.getNombre(),
                p.getActivo(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
