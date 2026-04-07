package gosa.erp.servicio.notificaciones;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class NotificacionConfigService {

    private final ConfiguracionNotificacionesRepository configRepo;

    @Transactional(readOnly = true)
    public ConfiguracionResponse obtener() {
        return ConfiguracionResponse.from(obtenerEntidad());
    }

    @Transactional
    public ConfiguracionResponse actualizar(ConfiguracionRequest request) {
        ConfiguracionNotificaciones config = obtenerEntidad();
        config.setEmailDestino(request.emailDestino());
        config.setWhatsappNumero(request.whatsappNumero());
        return ConfiguracionResponse.from(configRepo.save(config));
    }

    private ConfiguracionNotificaciones obtenerEntidad() {
        return configRepo.findFirstBy()
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No existe configuración de notificaciones"));
    }
}
