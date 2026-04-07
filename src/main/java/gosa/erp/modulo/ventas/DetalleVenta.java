package gosa.erp.modulo.ventas;

import gosa.erp.modulo.productos.CategoriaProducto;
import gosa.erp.modulo.productos.Presentacion;
import gosa.erp.modulo.productos.Variedad;
import gosa.erp.shared.auditing.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "detalle_ventas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetalleVenta extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "venta_id", nullable = false)
    private Venta venta;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    private CategoriaProducto categoria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variedad_id")
    private Variedad variedad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "presentacion_id")
    private Presentacion presentacion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Comercializacion comercializacion;

    @Column(precision = 10, scale = 3)
    private BigDecimal kg;

    @Column(precision = 10, scale = 3)
    private BigDecimal cantidad;

    @Column(name = "precio_kg", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;
}
