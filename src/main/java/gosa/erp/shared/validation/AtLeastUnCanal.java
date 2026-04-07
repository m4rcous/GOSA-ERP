package gosa.erp.shared.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = AtLeastUnCanalValidator.class)
@Documented
public @interface AtLeastUnCanal {
    String message() default "Debe especificarse al menos un canal de notificación (email o WhatsApp)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
