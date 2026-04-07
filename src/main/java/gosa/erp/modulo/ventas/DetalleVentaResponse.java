package gosa.erp.modulo.ventas;

import java.math.BigDecimal;

public record DetalleVentaResponse(
        Long id,
        Long variedadId,
        String variedadNombre,
        Long categoriaId,
        String categoriaNombre,
        Long presentacionId,
        String presentacionNombre,
        Integer gramaje,
        String unidad,
        Comercializacion comercializacion,
        BigDecimal kg,
        BigDecimal cantidad,
        BigDecimal precioUnitario,
        BigDecimal subtotal
) {
    static DetalleVentaResponse from(DetalleVenta d) {
        boolean esGranel = d.getPresentacion() == null;
        return new DetalleVentaResponse(
                d.getId(),
                d.getVariedad() != null ? d.getVariedad().getId() : null,
                d.getVariedad() != null ? d.getVariedad().getNombre() : null,
                d.getCategoria().getId(),
                d.getCategoria().getNombre(),
                esGranel ? null : d.getPresentacion().getId(),
                esGranel ? null : d.getPresentacion().getNombre(),
                esGranel ? null : d.getPresentacion().getGramaje(),
                esGranel ? "kg" : "unidades",
                d.getComercializacion(),
                d.getKg(),
                d.getCantidad(),
                d.getPrecioUnitario(),
                d.getSubtotal()
        );
    }
}
