package gosa.erp.modulo.productos;

import gosa.erp.shared.auditing.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

@Entity
@Table(name = "presentaciones")
@BatchSize(size = 30)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Presentacion extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column
    private Integer gramaje;

    @Column(nullable = false)
    @Builder.Default
    private Boolean activo = true;
}