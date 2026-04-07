package gosa.erp.modulo.productos;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VariedadCategoriaService {

    private final ProductoRepository productoRepository;
    private final VariedadRepository variedadRepository;
    private final CategoriaProductoRepository categoriaRepository;
    private final PresentacionRepository presentacionRepository;

    @Transactional(readOnly = true)
    public List<VariedadResponse> listarVariedades(Long productoId) {
        verificarProducto(productoId);
        return variedadRepository
                .findByProductoIdAndActivoTrueOrderByNombreAsc(productoId)
                .stream().map(VariedadResponse::from).toList();
    }

    @Transactional
    public VariedadResponse crearVariedad(VariedadRequest request) {
        Producto producto = verificarProducto(request.productoId());
        if (variedadRepository.existsByProductoIdAndNombreIgnoreCase(
                request.productoId(), request.nombre().trim())) {
            throw new ValidacionException(
                    "Ya existe una variedad con ese nombre para este producto");
        }
        Variedad variedad = Variedad.builder()
                .producto(producto)
                .nombre(request.nombre().trim())
                .activo(true)
                .build();
        return VariedadResponse.from(variedadRepository.save(variedad));
    }

    @Transactional
    public VariedadResponse desactivarVariedad(Long id) {
        Variedad variedad = variedadRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Variedad", id));
        variedad.setActivo(false);
        return VariedadResponse.from(variedadRepository.save(variedad));
    }

    @Transactional(readOnly = true)
    public List<CategoriaResponse> listarCategorias(Long productoId) {
        verificarProducto(productoId);
        return categoriaRepository
                .findByProductoIdAndActivoTrueOrderByNombreAsc(productoId)
                .stream().map(CategoriaResponse::from).toList();
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest request) {
        Producto producto = verificarProducto(request.productoId());
        if (categoriaRepository.existsByProductoIdAndNombreIgnoreCase(
                request.productoId(), request.nombre().trim())) {
            throw new ValidacionException(
                    "Ya existe una categoría con ese nombre para este producto");
        }
        CategoriaProducto categoria = CategoriaProducto.builder()
                .producto(producto)
                .nombre(request.nombre().trim())
                .activo(true)
                .build();
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional
    public CategoriaResponse desactivarCategoria(Long id) {
        CategoriaProducto categoria = categoriaRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
        categoria.setActivo(false);
        return CategoriaResponse.from(categoriaRepository.save(categoria));
    }

    @Transactional(readOnly = true)
    public CategoriaProducto obtenerCategoriaActiva(Long id) {
        return categoriaRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Categoría", id));
    }

    @Transactional(readOnly = true)
    public Variedad obtenerVariedadActiva(Long id) {
        return variedadRepository.findById(id)
                .filter(Variedad::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Variedad", id));
    }

    @Transactional(readOnly = true)
    public List<PresentacionResponse> listarPresentaciones(Long productoId) {
        verificarProducto(productoId);
        return presentacionRepository
                .findByProductoIdAndActivoTrueOrderByNombreAsc(productoId)
                .stream().map(PresentacionResponse::from).toList();
    }

    @Transactional
    public PresentacionResponse crearPresentacion(PresentacionRequest request) {
        Producto producto = verificarProducto(request.productoId());
        if (presentacionRepository.existsByProductoIdAndNombreIgnoreCase(
                request.productoId(), request.nombre().trim())) {
            throw new ValidacionException(
                    "Ya existe una presentación con ese nombre para este producto");
        }
        Presentacion presentacion = Presentacion.builder()
                .producto(producto)
                .nombre(request.nombre().trim())
                .gramaje(request.gramaje())
                .activo(true)
                .build();
        return PresentacionResponse.from(presentacionRepository.save(presentacion));
    }

    @Transactional
    public PresentacionResponse desactivarPresentacion(Long id) {
        Presentacion presentacion = presentacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presentación", id));
        presentacion.setActivo(false);
        return PresentacionResponse.from(presentacionRepository.save(presentacion));
    }

    @Transactional(readOnly = true)
    public Presentacion obtenerPresentacionActiva(Long id) {
        return presentacionRepository.findByIdAndActivoTrue(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presentación", id));
    }

    private Producto verificarProducto(Long productoId) {
        return productoRepository.findById(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Producto", productoId));
    }
}