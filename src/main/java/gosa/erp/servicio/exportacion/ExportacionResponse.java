package gosa.erp.servicio.exportacion;

public record ExportacionResponse(
        String nombreArchivo,
        String urlDrive,
        String mensaje
) {}
