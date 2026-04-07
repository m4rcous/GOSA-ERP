package gosa.erp.modulo.trabajadores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PagoResponse(
        Long id,
        Long trabajadorId,
        String trabajadorNombre,
        LocalDate fecha,
        String actividad,
        BigDecimal monto,
        BigDecimal horasTrabajadas,
        MetodoPago metodoPago,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static PagoResponse from(Pago p) {
        return new PagoResponse(
                p.getId(),
                p.getTrabajador().getId(),
                p.getTrabajador().getNombre(),
                p.getFecha(),
                p.getActividad(),
                p.getMonto(),
                p.getHorasTrabajadas(),
                p.getMetodoPago(),
                p.getCreatedAt(),
                p.getUpdatedAt()
        );
    }
}
