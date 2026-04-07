package gosa.erp.modulo.ventas;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record VentaResponse(
        Long id,
        Long productoId,
        String productoNombre,
        LocalDate fecha,
        TipoVenta tipoVenta,
        Integer numeroPesadas,
        BigDecimal precioTotal,
        String observaciones,
        List<DetalleVentaResponse> detalles,
        LocalDateTime createdAt
) {
    static VentaResponse from(Venta v) {
        return new VentaResponse(
                v.getId(),
                v.getProducto().getId(),
                v.getProducto().getNombre(),
                v.getFecha(),
                v.getTipoVenta(),
                v.getNumeroPesadas(),
                v.getPrecioTotal(),
                v.getObservaciones(),
                v.getDetalles().stream().map(DetalleVentaResponse::from).toList(),
                v.getCreatedAt()
        );
    }
}
