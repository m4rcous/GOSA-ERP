package gosa.erp.auth.service;

import gosa.erp.auth.model.LoginAttempt;
import gosa.erp.auth.repository.LoginAttemptRepository;
import gosa.erp.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

    private static final int MAX_INTENTOS_FALLIDOS = 5;
    private static final int VENTANA_MINUTOS        = 10;
    private static final int BLOQUEO_MINUTOS        = 15;

    private final LoginAttemptRepository loginAttemptRepository;
    private final UsuarioRepository usuarioRepository;

    @Transactional
    public void registrarIntento(String username, boolean exitoso) {
        LoginAttempt intento = LoginAttempt.builder()
                .username(username)
                .fechaHora(LocalDateTime.now())
                .exitoso(exitoso)
                .build();
        loginAttemptRepository.save(intento);

        if (!exitoso) {
            evaluarBloqueo(username);
        }
    }

    private void evaluarBloqueo(String username) {
        LocalDateTime ventanaDesde = LocalDateTime.now().minusMinutes(VENTANA_MINUTOS);
        long fallidosRecientes = loginAttemptRepository
                .contarIntentosFallidosDesde(username, ventanaDesde);

        if (fallidosRecientes >= MAX_INTENTOS_FALLIDOS) {
            usuarioRepository.findByUsername(username).ifPresent(usuario -> {
                usuario.setBloqueadoHasta(LocalDateTime.now().plusMinutes(BLOQUEO_MINUTOS));
                usuarioRepository.save(usuario);
            });
        }
    }
}
