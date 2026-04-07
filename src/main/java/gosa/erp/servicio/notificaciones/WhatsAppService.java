package gosa.erp.servicio.notificaciones;

import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Slf4j
@Service
public class WhatsAppService {

    private final String apiUrl;
    private final String apiToken;
    private final RestClient restClient;

    public WhatsAppService(
            @Value("${app.whatsapp.api-url:}") String apiUrl,
            @Value("${app.whatsapp.api-token:}") String apiToken) {
        this.apiUrl = apiUrl;
        this.apiToken = apiToken;
        this.restClient = RestClient.create();
    }

    public void enviarResumen(String numero, String mensaje) {
        if (apiUrl == null || apiUrl.isBlank()) {
            throw new IllegalStateException(
                    "WhatsApp no configurado: app.whatsapp.api-url vacío");
        }

        restClient.post()
                .uri(apiUrl + "/messages")
                .header("Authorization", "Bearer " + apiToken)
                .header("Content-Type", "application/json")
                .body(Map.of("to", numero, "body", mensaje))
                .retrieve()
                .toBodilessEntity();

        log.info("WhatsApp enviado a {}", numero);
    }
}
