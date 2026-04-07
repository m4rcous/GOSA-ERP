package gosa.erp.servicio.exportacion;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exportacion")
@RequiredArgsConstructor
public class ExportacionController {

    private final ExportacionService exportacionService;

    @PostMapping
    public ResponseEntity<ExportacionResponse> exportar(
            @Valid @RequestBody ExportacionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(exportacionService.exportar(request));
    }
}
