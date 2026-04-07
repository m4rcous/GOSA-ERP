package gosa.erp.shared.validation;

import gosa.erp.servicio.notificaciones.ConfiguracionRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastUnCanalValidator
        implements ConstraintValidator<AtLeastUnCanal, ConfiguracionRequest> {

    @Override
    public boolean isValid(ConfiguracionRequest value, ConstraintValidatorContext context) {
        if (value == null) return true;
        boolean tieneEmail = value.emailDestino()   != null && !value.emailDestino().isBlank();
        boolean tieneWhatsapp = value.whatsappNumero() != null && !value.whatsappNumero().isBlank();
        return tieneEmail || tieneWhatsapp;
    }
}
