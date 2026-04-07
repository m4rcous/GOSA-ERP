package gosa.erp.modulo.productos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

record VariedadRequest(
        @NotNull(message = "es obligatorio")
        Long productoId,

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String nombre
) {}

record CategoriaRequest(
        @NotNull(message = "es obligatorio")
        Long productoId,

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String nombre
) {}

record VariedadResponse(
        Long id,
        Long productoId,
        String productoNombre,
        String nombre,
        Boolean activo
) {
    static VariedadResponse from(Variedad v) {
        return new VariedadResponse(
                v.getId(),
                v.getProducto().getId(),
                v.getProducto().getNombre(),
                v.getNombre(),
                v.getActivo()
        );
    }
}

record CategoriaResponse(
        Long id,
        Long productoId,
        String productoNombre,
        String nombre,
        Boolean esBarre,
        Boolean activo
) {
    static CategoriaResponse from(CategoriaProducto c) {
        return new CategoriaResponse(
                c.getId(),
                c.getProducto().getId(),
                c.getProducto().getNombre(),
                c.getNombre(),
                c.esBarre(),
                c.getActivo()
        );
    }
}

record PresentacionRequest(
        @NotNull(message = "es obligatorio")
        Long productoId,

        @NotBlank(message = "es obligatorio")
        @Size(max = 100, message = "no puede superar los 100 caracteres")
        String nombre,

        Integer gramaje
) {}

record PresentacionResponse(
        Long id,
        Long productoId,
        String productoNombre,
        String nombre,
        Integer gramaje,
        Boolean activo
) {
    static PresentacionResponse from(Presentacion p) {
        return new PresentacionResponse(
                p.getId(),
                p.getProducto().getId(),
                p.getProducto().getNombre(),
                p.getNombre(),
                p.getGramaje(),
                p.getActivo()
        );
    }
}