package gosa.erp.servicio.notificaciones;

import gosa.erp.modulo.reportes.ReporteRentabilidadDTO;
import gosa.erp.modulo.reportes.ReporteService;
import gosa.erp.modulo.reportes.VentasPorProductoDTO;
import gosa.erp.shared.util.FechaUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificacionService {

    private static final int MAX_REINTENTOS = 3;

    private final EmailService                          emailService;
    private final WhatsAppService                       whatsAppService;
    private final LogNotificacionRepository             logRepo;
    private final ConfiguracionNotificacionesRepository configRepo;
    private final ReporteService reporteService;

    @Scheduled(cron = "0 0 23 28-31 * ?")
    public void dispararResumenMensualProgramado() {
        if (FechaUtil.esUltimoDiaDelMes()) {
            log.info("Último día del mes — generando Resumen_Mensual");
            generarYEnviarResumenMensual();
        }
    }

    @Scheduled(fixedDelay = 10 * 60 * 1000)
    @Transactional
    public void reintentarEnviosPendientes() {
        List<LogNotificacion> pendientes = logRepo.findAll().stream()
                .filter(l -> l.getEstado() == EstadoNotificacion.REINTENTANDO
                        && l.getIntento() < MAX_REINTENTOS)
                .toList();

        for (LogNotificacion log : pendientes) {
            reintentarEnvio(log);
        }
    }

    @Transactional
    public void generarYEnviarResumenMensual() {
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        LocalDate inicio = mesAnterior.atDay(1);
        LocalDate fin    = mesAnterior.atEndOfMonth();

        String contenido = construirContenidoResumen(inicio, fin, mesAnterior);

        ConfiguracionNotificaciones config = configRepo.findFirstBy()
                .orElseThrow(() -> new IllegalStateException(
                        "No existe configuración de notificaciones"));

        if (config.getEmailDestino() != null && !config.getEmailDestino().isBlank()) {
            enviarEmail(config.getEmailDestino(), contenido, mesAnterior, 1);
        }

        if (config.getWhatsappNumero() != null && !config.getWhatsappNumero().isBlank()) {
            enviarWhatsApp(config.getWhatsappNumero(), contenido, mesAnterior, 1);
        }
    }

    private void enviarEmail(String destino, String contenido,
                             YearMonth mes, int intento) {
        String asunto = "Resumen Fundo — " + mes.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        try {
            emailService.enviarResumen(destino, asunto, contenido);
            registrarLog(TipoNotificacion.EMAIL, EstadoNotificacion.ENVIADO, intento, null);
            log.info("Email enviado correctamente (intento {})", intento);
        } catch (Exception e) {
            log.warn("Fallo al enviar email (intento {}): {}", intento, e.getMessage());
            EstadoNotificacion estado = intento >= MAX_REINTENTOS
                    ? EstadoNotificacion.FALLIDO
                    : EstadoNotificacion.REINTENTANDO;
            registrarLog(TipoNotificacion.EMAIL, estado, intento, e.getMessage());
        }
    }

    private void enviarWhatsApp(String numero, String contenido,
                                YearMonth mes, int intento) {
        try {
            whatsAppService.enviarResumen(numero, contenido);
            registrarLog(TipoNotificacion.WHATSAPP, EstadoNotificacion.ENVIADO, intento, null);
            log.info("WhatsApp enviado correctamente (intento {})", intento);
        } catch (Exception e) {
            log.warn("Fallo al enviar WhatsApp (intento {}): {}", intento, e.getMessage());
            EstadoNotificacion estado = intento >= MAX_REINTENTOS
                    ? EstadoNotificacion.FALLIDO
                    : EstadoNotificacion.REINTENTANDO;
            registrarLog(TipoNotificacion.WHATSAPP, estado, intento, e.getMessage());
        }
    }

    private void reintentarEnvio(LogNotificacion logPendiente) {
        ConfiguracionNotificaciones config = configRepo.findFirstBy().orElse(null);
        if (config == null) return;

        int siguienteIntento = logPendiente.getIntento() + 1;
        YearMonth mesAnterior = YearMonth.now().minusMonths(1);
        LocalDate inicio = mesAnterior.atDay(1);
        LocalDate fin = mesAnterior.atEndOfMonth();
        String contenido = construirContenidoResumen(inicio, fin, mesAnterior);

        if (logPendiente.getTipo() == TipoNotificacion.EMAIL
                && config.getEmailDestino() != null) {
            enviarEmail(config.getEmailDestino(), contenido, mesAnterior, siguienteIntento);
        } else if (logPendiente.getTipo() == TipoNotificacion.WHATSAPP
                && config.getWhatsappNumero() != null) {
            enviarWhatsApp(config.getWhatsappNumero(), contenido, mesAnterior, siguienteIntento);
        }

        logPendiente.setEstado(EstadoNotificacion.FALLIDO);
        logRepo.save(logPendiente);
    }

    String construirContenidoResumen(LocalDate inicio, LocalDate fin, YearMonth mes) {
        ReporteRentabilidadDTO rentabilidad = reporteService.calcularRentabilidad(inicio, fin);
        List<VentasPorProductoDTO> ventasPorProducto =
                reporteService.ventasPorProducto(inicio, fin);

        StringBuilder sb = new StringBuilder();
        sb.append("=== RESUMEN MENSUAL FUNDO AGRÍCOLA ===\n");
        sb.append("Período: ").append(mes.format(DateTimeFormatter.ofPattern("MMMM yyyy")))
                .append("\n\n");

        sb.append("INGRESOS TOTALES:  S/ ").append(rentabilidad.ingresosTotales()).append("\n");
        sb.append("GASTOS TOTALES:    S/ ").append(rentabilidad.gastosTotales()).append("\n");
        sb.append("GANANCIA NETA:     S/ ").append(rentabilidad.gananciaNeta()).append("\n\n");

        sb.append("DESGLOSE DE GASTOS:\n");
        sb.append("  - Insumos:       S/ ").append(rentabilidad.gastosInsumos()).append("\n");
        sb.append("  - Mantenimiento: S/ ").append(rentabilidad.gastosMantenimiento()).append("\n");
        sb.append("  - Mano de obra:  S/ ").append(rentabilidad.gastosManoObra()).append("\n\n");

        if (!ventasPorProducto.isEmpty()) {
            VentasPorProductoDTO masVendido = ventasPorProducto.stream()
                    .max((a, b) -> a.totalKg().compareTo(b.totalKg()))
                    .orElseThrow();
            sb.append("PRODUCTO MÁS VENDIDO: ").append(masVendido.productoNombre())
                    .append(" (").append(masVendido.totalKg()).append(" kg)\n");
        } else {
            sb.append("PRODUCTO MÁS VENDIDO: Sin ventas en el período\n");
        }

        return sb.toString();
    }

    private void registrarLog(TipoNotificacion tipo, EstadoNotificacion estado,
                              int intento, String mensaje) {
        logRepo.save(LogNotificacion.builder()
                .tipo(tipo)
                .estado(estado)
                .intento(intento)
                .mensaje(mensaje)
                .fechaHora(LocalDateTime.now())
                .build());
    }
}
