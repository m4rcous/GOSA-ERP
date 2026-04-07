package gosa.erp.modulo.productos;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class VariedadCategoriaController {

    private final VariedadCategoriaService service;

    @GetMapping("/api/productos/{productoId}/variedades")
    public List<VariedadResponse> listarVariedades(@PathVariable Long productoId) {
        return service.listarVariedades(productoId);
    }

    @PostMapping("/api/productos/variedades")
    public ResponseEntity<VariedadResponse> crearVariedad(
            @Valid @RequestBody VariedadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearVariedad(request));
    }

    @PatchMapping("/api/productos/variedades/{id}/desactivar")
    public ResponseEntity<VariedadResponse> desactivarVariedad(@PathVariable Long id) {
        return ResponseEntity.ok(service.desactivarVariedad(id));
    }

    @GetMapping("/api/productos/{productoId}/categorias")
    public List<CategoriaResponse> listarCategorias(@PathVariable Long productoId) {
        return service.listarCategorias(productoId);
    }

    @PostMapping("/api/productos/categorias")
    public ResponseEntity<CategoriaResponse> crearCategoria(
            @Valid @RequestBody CategoriaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crearCategoria(request));
    }

    @PatchMapping("/api/productos/categorias/{id}/desactivar")
    public ResponseEntity<CategoriaResponse> desactivarCategoria(@PathVariable Long id) {
        return ResponseEntity.ok(service.desactivarCategoria(id));
    }

    @GetMapping("/api/productos/{productoId}/presentaciones")
    public List<PresentacionResponse> listarPresentaciones(@PathVariable Long productoId) {
        return service.listarPresentaciones(productoId);
    }

    @PostMapping("/api/productos/presentaciones")
    public ResponseEntity<PresentacionResponse> crearPresentacion(
            @Valid @RequestBody PresentacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.crearPresentacion(request));
    }

    @PatchMapping("/api/productos/presentaciones/{id}/desactivar")
    public ResponseEntity<PresentacionResponse> desactivarPresentacion(@PathVariable Long id) {
        return ResponseEntity.ok(service.desactivarPresentacion(id));
    }
}
