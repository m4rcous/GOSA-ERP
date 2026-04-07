package gosa.erp.modulo.productos;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findByActivoTrueOrderByNombreAsc()
                .stream()
                .map(ProductoResponse::from)
                .toList();
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        if (productoRepository.existsByNombreIgnoreCase(request.nombre().trim())) {
            throw new ValidacionException("Ya existe un producto con ese nombre");
        }

        Producto producto = Producto.builder()
                .nombre(request.nombre().trim())
                .activo(true)
                .build();

        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional
    public ProductoResponse desactivar(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));

        producto.setActivo(false);
        return ProductoResponse.from(productoRepository.save(producto));
    }

    @Transactional(readOnly = true)
    public Producto obtenerActivoPorId(Long id) {
        Producto producto = productoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", id));

        if (!producto.getActivo()) {
            throw new ValidacionException("El producto seleccionado no está disponible");
        }

        return producto;
    }
}
