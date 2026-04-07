package gosa.erp.servicio.notificaciones;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notificaciones")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class NotificacionController {

    private final NotificacionConfigService notificacionConfigService;

    @GetMapping("/config")
    public ConfiguracionResponse obtenerConfig() {
        return notificacionConfigService.obtener();
    }

    @PutMapping("/config")
    public ConfiguracionResponse actualizarConfig(
            @Valid @RequestBody ConfiguracionRequest request) {
        return notificacionConfigService.actualizar(request);
    }
}
