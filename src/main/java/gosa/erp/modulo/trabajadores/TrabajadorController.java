package gosa.erp.modulo.trabajadores;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trabajadores")
@RequiredArgsConstructor
public class TrabajadorController {

    private final TrabajadorService trabajadorService;

    @GetMapping
    public List<TrabajadorResponse> listar(
            @RequestParam(required = false) TipoTrabajador tipo) {
        if (tipo != null) {
            return trabajadorService.listarPorTipo(tipo);
        }
        return trabajadorService.listar();
    }

    @PostMapping
    public ResponseEntity<TrabajadorResponse> crear(
            @Valid @RequestBody TrabajadorRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(trabajadorService.crear(request));
    }

    @PatchMapping("/{id}/desactivar")
    public ResponseEntity<TrabajadorResponse> desactivar(@PathVariable Long id) {
        return ResponseEntity.ok(trabajadorService.desactivar(id));
    }
}
