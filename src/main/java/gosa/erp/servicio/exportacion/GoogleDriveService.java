package gosa.erp.servicio.exportacion;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
public class GoogleDriveService {

    @Value("${app.export.temp-dir:/tmp/fundo-exports}")
    private String tempDir;

    @Value("${app.google-drive.credentials-path:}")
    private String credentialsPath;

    @Value("${app.google-drive.folder-id:}")
    private String folderId;

    public ExportacionResponse subirArchivo(byte[] contenido, String nombreArchivo) {
        if (credentialsPath == null || credentialsPath.isBlank()) {
            String rutaLocal = guardarLocalmente(contenido, nombreArchivo);
            log.info("Google Drive no configurado — archivo guardado localmente: {}", rutaLocal);
            return new ExportacionResponse(nombreArchivo, null,
                    "Archivo generado y guardado localmente (Google Drive no configurado): " + rutaLocal);
        }

        try {
            String url = llamarApiDrive(contenido, nombreArchivo);
            log.info("Archivo exportado a Google Drive: {}", nombreArchivo);
            return new ExportacionResponse(nombreArchivo, url,
                    "Archivo generado y subido correctamente a Google Drive.");

        } catch (Exception e) {
            log.error("Error al subir archivo a Google Drive: {}", e.getMessage());
            String rutaLocal = guardarLocalmente(contenido, nombreArchivo);
            throw new ExportacionException(
                    "Error al subir el archivo a Google Drive. " +
                            "El archivo fue conservado localmente en: " + rutaLocal);
        }
    }

    private String llamarApiDrive(byte[] contenido, String nombreArchivo) throws IOException {
        if (credentialsPath == null || credentialsPath.isBlank()) {
            throw new IOException("Google Drive no configurado: app.google-drive.credentials-path vacío");
        }

        /*
         * TODO: implementación real con Google Drive API v3
         *
         * GoogleCredentials credentials = GoogleCredentials
         *         .fromStream(new FileInputStream(credentialsPath))
         *         .createScoped(DriveScopes.DRIVE_FILE);
         *
         * Drive driveService = new Drive.Builder(
         *         GoogleNetHttpTransport.newTrustedTransport(),
         *         GsonFactory.getDefaultInstance(),
         *         new HttpCredentialsAdapter(credentials))
         *         .setApplicationName("fundo-erp")
         *         .build();
         *
         * com.google.api.services.drive.model.File fileMetadata =
         *         new com.google.api.services.drive.model.File();
         * fileMetadata.setName(nombreArchivo);
         * fileMetadata.setParents(List.of(folderId));
         *
         * AbstractInputStreamContent mediaContent =
         *         new ByteArrayContent(
         *                 "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
         *                 contenido);
         *
         * com.google.api.services.drive.model.File file = driveService.files()
         *         .create(fileMetadata, mediaContent)
         *         .setFields("id, webViewLink")
         *         .execute();
         *
         * return file.getWebViewLink();
         */

        throw new IOException("Implementación de Google Drive API pendiente de configuración");
    }

    private String guardarLocalmente(byte[] contenido, String nombreArchivo) {
        try {
            Path dir = Paths.get(tempDir);
            Files.createDirectories(dir);
            Path ruta = dir.resolve(nombreArchivo);
            Files.write(ruta, contenido);
            log.info("Archivo conservado localmente en: {}", ruta.toAbsolutePath());
            return ruta.toAbsolutePath().toString();
        } catch (IOException ex) {
            log.error("No se pudo guardar localmente: {}", ex.getMessage());
            return tempDir + "/" + nombreArchivo + " (no se pudo escribir en disco)";
        }
    }
}
