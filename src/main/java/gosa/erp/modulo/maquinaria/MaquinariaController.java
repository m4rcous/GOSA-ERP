package gosa.erp.modulo.maquinaria;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/maquinaria")
@RequiredArgsConstructor
public class MaquinariaController {

    private final MaquinariaService maquinariaService;

    @GetMapping
    public List<MaquinariaResponse> listar() {
        return maquinariaService.listar();
    }

    @PostMapping
    public ResponseEntity<MaquinariaResponse> registrar(
            @Valid @RequestBody MaquinariaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maquinariaService.registrar(request));
    }

    @GetMapping("/{id}/mantenimientos")
    public Page<MantenimientoResponse> listarMantenimientos(
            @PathVariable Long id,
            @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return maquinariaService.listarMantenimientos(id, pageable);
    }

    @PostMapping("/{id}/mantenimientos")
    public ResponseEntity<MantenimientoResponse> registrarMantenimiento(
            @PathVariable Long id,
            @Valid @RequestBody MantenimientoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(maquinariaService.registrarMantenimiento(id, request));
    }
}
