package gosa.erp.modulo.ventas;

import gosa.erp.modulo.productos.*;
import gosa.erp.shared.exception.RecursoNoEncontradoException;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoRepository productoRepository;
    private final VariedadCategoriaService categoriaService;

    @Transactional(readOnly = true)
    public Page<VentaResponse> listar(Pageable pageable) {
        return ventaRepository.findAllByOrderByFechaDesc(pageable)
                .map(VentaResponse::from);
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Long id) {
        return VentaResponse.from(buscarVenta(id));
    }

    @Transactional
    public VentaResponse registrar(VentaRequest request) {
        Producto producto = productoRepository.findById(request.productoId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto", request.productoId()));

        List<DetalleVenta> detalles = request.detalles().stream()
                .map(dto -> construirDetalle(dto, producto, request.tipoVenta()))
                .toList();

        BigDecimal precioTotal = detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Venta venta = Venta.builder()
                .producto(producto)
                .fecha(request.fecha())
                .tipoVenta(request.tipoVenta())
                .numeroPesadas(detalles.size())
                .precioTotal(precioTotal)
                .observaciones(request.observaciones())
                .build();

        detalles.forEach(d -> {
            d.setVenta(venta);
            venta.getDetalles().add(d);
        });

        return VentaResponse.from(ventaRepository.save(venta));
    }

    private DetalleVenta construirDetalle(DetalleVentaRequest dto,
                                          Producto producto,
                                          TipoVenta tipoVenta) {

        CategoriaProducto categoria =
                categoriaService.obtenerCategoriaActiva(dto.categoriaId());
        if (!categoria.getProducto().getId().equals(producto.getId())) {
            throw new ValidacionException(
                    "La categoría '" + categoria.getNombre() +
                            "' no pertenece al producto '" + producto.getNombre() + "'");
        }

        if (tipoVenta == TipoVenta.AL_BARRE) {
            if (!categoria.esBarre()) {
                throw new ValidacionException(
                        "En venta AL_BARRE todas las categorías deben ser 'Barre'");
            }
            if (dto.variedadId() != null) {
                throw new ValidacionException(
                        "En venta AL_BARRE no se debe especificar variedad");
            }
        } else {
            if (categoria.esBarre()) {
                throw new ValidacionException(
                        "En venta POR_CATEGORIA no se puede usar la categoría 'Barre'");
            }
        }

        Variedad variedad = null;
        if (dto.variedadId() != null) {
            variedad = categoriaService.obtenerVariedadActiva(dto.variedadId());
            if (!variedad.getProducto().getId().equals(producto.getId())) {
                throw new ValidacionException(
                        "La variedad '" + variedad.getNombre() +
                                "' no pertenece al producto '" + producto.getNombre() + "'");
            }
        }

        BigDecimal subtotal;
        Presentacion presentacion = null;
        BigDecimal kg = null;
        BigDecimal cantidad = null;

        if (dto.presentacionId() == null) {
            if (dto.kg() == null) {
                throw new ValidacionException(
                        "kg es obligatorio cuando no hay presentación (venta a granel)");
            }
            kg = dto.kg();
            subtotal = kg.multiply(dto.precioUnitario())
                    .setScale(2, RoundingMode.HALF_UP);
        } else {
            if (dto.cantidad() == null) {
                throw new ValidacionException(
                        "cantidad es obligatoria cuando hay presentación");
            }
            presentacion = categoriaService.obtenerPresentacionActiva(dto.presentacionId());
            if (!presentacion.getProducto().getId().equals(producto.getId())) {
                throw new ValidacionException(
                        "La presentación '" + presentacion.getNombre() +
                                "' no pertenece al producto '" + producto.getNombre() + "'");
            }
            cantidad = dto.cantidad();
            subtotal = cantidad.multiply(dto.precioUnitario())
                    .setScale(2, RoundingMode.HALF_UP);
        }

        return DetalleVenta.builder()
                .categoria(categoria)
                .variedad(variedad)
                .presentacion(presentacion)
                .comercializacion(dto.comercializacion())
                .kg(kg)
                .cantidad(cantidad)
                .precioUnitario(dto.precioUnitario())
                .subtotal(subtotal)
                .build();
    }

    BigDecimal calcularTotal(BigDecimal cantidad, BigDecimal precio) {
        return cantidad.multiply(precio).setScale(2, RoundingMode.HALF_UP);
    }

    private Venta buscarVenta(Long id) {
        return ventaRepository.findByIdCompleto(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Venta", id));
    }
}
