package gosa.erp.modulo.trabajadores;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    public Page<PagoResponse> listar(
            @RequestParam(required = false) Long trabajadorId,
            @PageableDefault(size = 20, sort = "fecha", direction = Sort.Direction.DESC)
            Pageable pageable) {
        if (trabajadorId != null) {
            return pagoService.listarPorTrabajador(trabajadorId, pageable);
        }
        return pagoService.listar(pageable);
    }

    @PostMapping
    public ResponseEntity<PagoResponse> registrar(
            @Valid @RequestBody PagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(pagoService.registrar(request));
    }
}
