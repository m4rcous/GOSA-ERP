package gosa.erp.servicio.notificaciones;

import gosa.erp.shared.validation.AtLeastUnCanal;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

@AtLeastUnCanal
public record ConfiguracionRequest(

        @Email(message = "debe ser una dirección de email válida")
        @Size(max = 150, message = "no puede superar los 150 caracteres")
        String emailDestino,

        @Size(max = 20, message = "no puede superar los 20 caracteres")
        String whatsappNumero
) {}
