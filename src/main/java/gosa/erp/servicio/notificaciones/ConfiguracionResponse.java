package gosa.erp.servicio.notificaciones;

import java.time.LocalDateTime;

public record ConfiguracionResponse(
        Long id,
        String emailDestino,
        String whatsappNumero,
        LocalDateTime updatedAt
) {
    static ConfiguracionResponse from(ConfiguracionNotificaciones c) {
        return new ConfiguracionResponse(
                c.getId(),
                c.getEmailDestino(),
                c.getWhatsappNumero(),
                c.getUpdatedAt()
        );
    }
}
