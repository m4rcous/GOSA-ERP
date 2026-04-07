package gosa.erp.servicio.notificaciones;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "configuracion_notificaciones")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConfiguracionNotificaciones {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email_destino", length = 150)
    private String emailDestino;

    @Column(name = "whatsapp_numero", length = 20)
    private String whatsappNumero;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    void actualizarTimestamp() {
        this.updatedAt = LocalDateTime.now();
    }
}
