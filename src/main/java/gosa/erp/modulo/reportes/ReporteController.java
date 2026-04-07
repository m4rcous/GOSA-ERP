package gosa.erp.modulo.reportes;

import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping("/rentabilidad")
    public ReporteRentabilidadDTO rentabilidad(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.calcularRentabilidad(inicio, fin);
    }

    @GetMapping("/ventas-por-producto")
    public List<VentasPorProductoDTO> ventasPorProducto(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.ventasPorProducto(inicio, fin);
    }

    @GetMapping("/gastos-por-categoria")
    public List<GastosPorCategoriaDTO> gastosPorCategoria(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.gastosPorCategoria(inicio, fin);
    }

    @GetMapping("/evolucion-mensual")
    public List<EvolucionMensualDTO> evolucionMensual(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.evolucionMensual(inicio, fin);
    }

    @GetMapping("/precio-promedio-kg")
    public List<PrecioPromedioKgDTO> precioPromedioKg(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.precioPromedioKg(inicio, fin);
    }

    @GetMapping("/maquinaria")
    public List<ReporteMaquinariaDTO> maquinaria(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.reporteMaquinaria(inicio, fin);
    }

    @GetMapping("/mano-obra")
    public ReporteManoObraDTO manoObra(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.reporteManoObra(inicio, fin);
    }

    @GetMapping("/canales")
    public ReporteCanalesDTO canales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.reporteCanales(inicio, fin);
    }

    @GetMapping("/tendencia")
    public List<ReporteTendenciaDTO> tendencia(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.reporteTendencia(inicio, fin);
    }

    @GetMapping("/margen-por-producto")
    public List<MargenProductoDTO> margenPorProducto(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return reporteService.margenPorProducto(inicio, fin);
    }
}
