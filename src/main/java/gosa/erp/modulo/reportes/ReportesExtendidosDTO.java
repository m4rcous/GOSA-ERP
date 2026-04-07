package gosa.erp.modulo.reportes;

import java.math.BigDecimal;
import java.util.List;

record AlertaMaquinariaDTO(
        String tipo,
        String nivel,
        String mensaje
) {}

record ReporteMaquinariaDTO(
        Long maquinariaId,
        String maquinaNombre,
        String tipo,
        String estado,
        Integer totalMantenimientos,
        BigDecimal costoTotal,
        BigDecimal costoPromedio,
        AlertaMaquinariaDTO alerta
) {}

record ReporteManoObraDTO(
        BigDecimal totalFijos,
        BigDecimal totalTemporales,
        BigDecimal total,
        BigDecimal porcentajeFijos,
        BigDecimal porcentajeTemporales,
        List<ManoObraMensualDTO> detalleMensual
) {}

record ManoObraMensualDTO(
        Integer anio,
        Integer mes,
        BigDecimal fijos,
        BigDecimal temporales,
        BigDecimal total
) {}

record ReporteCanalesDTO(
        CanalGranelDTO granel,
        List<CanalPresentacionDTO> presentaciones,
        BigDecimal ingresoTotalGranel,
        BigDecimal ingresoTotalPresentaciones,
        BigDecimal ingresoTotal
) {}

record CanalGranelDTO(
        BigDecimal totalKg,
        BigDecimal ingresoTotal,
        BigDecimal ingresoMayorista,
        BigDecimal ingresoMinorista
) {}

record CanalPresentacionDTO(
        String presentacionNombre,
        Integer gramaje,
        BigDecimal totalUnidades,
        BigDecimal ingresoTotal,
        BigDecimal ingresoMayorista,
        BigDecimal ingresoMinorista
) {}

record ReporteTendenciaDTO(
        Integer anio,
        Integer mes,
        String mesNombre,
        BigDecimal ingresos,
        BigDecimal gastos,
        BigDecimal ganancia,
        BigDecimal variacionGanancia
) {}

record MargenProductoDTO(
        String productoNombre,
        BigDecimal ingresoTotal,
        BigDecimal porcentajeIngreso,
        BigDecimal gastoAsignado,
        BigDecimal margenNeto,
        BigDecimal margenPorcentaje,
        String advertencia
) {}