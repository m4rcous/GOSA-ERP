package gosa.erp.modulo.compras;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CompraResponse(
        Long id,
        LocalDate fecha,
        TipoInsumo tipoInsumo,
        String descripcion,
        BigDecimal cantidad,
        BigDecimal precioUnitario,
        String proveedor,
        BigDecimal total,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static CompraResponse from(CompraInsumo c) {
        return new CompraResponse(
                c.getId(),
                c.getFecha(),
                c.getTipoInsumo(),
                c.getDescripcion(),
                c.getCantidad(),
                c.getPrecioUnitario(),
                c.getProveedor(),
                c.getTotal(),
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
