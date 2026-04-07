package gosa.erp.servicio.notificaciones;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ConfiguracionNotificacionesRepository
        extends JpaRepository<ConfiguracionNotificaciones, Long> {

    Optional<ConfiguracionNotificaciones> findFirstBy();
}
