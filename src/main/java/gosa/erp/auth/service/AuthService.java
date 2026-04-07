package gosa.erp.auth.service;

import gosa.erp.auth.dto.LoginRequest;
import gosa.erp.auth.dto.LoginResponse;
import gosa.erp.auth.model.Usuario;
import gosa.erp.auth.repository.UsuarioRepository;
import gosa.erp.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Lógica de autenticación.
 * Req 8.2: validar credenciales y emitir JWT.
 * Req 8.3: mensaje genérico "Credenciales inválidas" para usuario inexistente O contraseña incorrecta.
 * Req 8.6: contraseñas almacenadas con bcrypt.
 * Req 8.7: registrar cada intento en login_attempts.
 * Req 8.8: rechazar login si la cuenta está bloqueada.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final String ERROR_CREDENCIALES = "Credenciales inválidas";

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final LoginAttemptService  loginAttemptService;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        // Buscar usuario — si no existe, registrar intento fallido con el username enviado
        // y retornar el mismo mensaje genérico (Req 8.3: no revelar si usuario o contraseña son incorrectos)
        Usuario usuario = usuarioRepository.findByUsername(request.username())
                .orElseGet(() -> {
                    loginAttemptService.registrarIntento(request.username(), false);
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ERROR_CREDENCIALES);
                });

        // Verificar bloqueo antes de validar contraseña (Req 8.8)
        if (usuario.estaBloqueado()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Cuenta bloqueada temporalmente. Intente en 15 minutos");
        }

        // Validar contraseña con bcrypt (Req 8.6)
        if (!passwordEncoder.matches(request.password(), usuario.getPasswordHash())) {
            loginAttemptService.registrarIntento(request.username(), false);
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, ERROR_CREDENCIALES);
        }

        // Login exitoso
        loginAttemptService.registrarIntento(request.username(), true);
        String token = jwtUtil.generarToken(usuario.getUsername(), usuario.getRol());
        return new LoginResponse(token, usuario.getRol().name());
    }
}
