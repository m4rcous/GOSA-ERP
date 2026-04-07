package gosa.erp.modulo.maquinaria;

import gosa.erp.shared.auditing.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "maquinaria")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Maquinaria extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoMaquinaria estado;

    @Column(name = "fecha_adquisicion")
    private LocalDate fechaAdquisicion;
}
