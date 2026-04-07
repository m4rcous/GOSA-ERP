package gosa.erp.modulo.reportes;

import gosa.erp.modulo.trabajadores.TipoTrabajador;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReporteService {

    private final ReporteVentasQuery ventasQuery;
    private final ReporteGastosQuery gastosQuery;
    private final ReporteMaquinariaQuery maquinariaQuery;
    private final ReporteManoObraQuery manoObraQuery;
    private final ReporteCanalesQuery canalesQuery;

    @Transactional(readOnly = true)
    public ReporteRentabilidadDTO calcularRentabilidad(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        BigDecimal ingresos = ventasQuery.sumaTotalVentas(inicio, fin);
        BigDecimal gastosInsumos = gastosQuery.sumaGastosInsumos(inicio, fin);
        BigDecimal gastosMantenimiento = gastosQuery.sumaGastosMantenimiento(inicio, fin);
        BigDecimal gastosManoObra = gastosQuery.sumaGastosManoObra(inicio, fin);
        BigDecimal gastosTotales = gastosInsumos.add(gastosMantenimiento).add(gastosManoObra);
        BigDecimal gananciaNeta = ingresos.subtract(gastosTotales);
        return new ReporteRentabilidadDTO(
                scale(ingresos), scale(gastosTotales), scale(gananciaNeta),
                scale(gastosInsumos), scale(gastosMantenimiento), scale(gastosManoObra));
    }

    @Transactional(readOnly = true)
    public List<VentasPorProductoDTO> ventasPorProducto(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        return ventasQuery.ventasPorProducto(inicio, fin).stream()
                .map(d -> new VentasPorProductoDTO(
                        d.productoNombre(),
                        scale(d.totalKg()),
                        scale(d.ingresoTotal())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GastosPorCategoriaDTO> gastosPorCategoria(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        return List.of(
                new GastosPorCategoriaDTO("Insumos",
                        scale(gastosQuery.sumaGastosInsumos(inicio, fin))),
                new GastosPorCategoriaDTO("Mantenimiento",
                        scale(gastosQuery.sumaGastosMantenimiento(inicio, fin))),
                new GastosPorCategoriaDTO("Mano de obra",
                        scale(gastosQuery.sumaGastosManoObra(inicio, fin))));
    }

    @Transactional(readOnly = true)
    public List<EvolucionMensualDTO> evolucionMensual(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        return ventasQuery.evolucionMensual(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<PrecioPromedioKgDTO> precioPromedioKg(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        return ventasQuery.precioPromedioKg(inicio, fin).stream()
                .map(d -> new PrecioPromedioKgDTO(
                        d.productoNombre(),
                        scale(d.precioPromedioKg())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReporteMaquinariaDTO> reporteMaquinaria(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);
        return maquinariaQuery.gastoPorMaquinaria(inicio, fin).stream()
                .map(row -> {
                    try {
                        Long maquinariaId = row[0] instanceof Number n ? n.longValue()
                                : Long.parseLong(row[0].toString());
                        String nombre = row[1] != null ? row[1].toString() : "";
                        String tipo = row[2] != null ? row[2].toString() : "";
                        String estado = row[3] != null ? row[3].toString() : "";
                        long count = row[4] instanceof Number n ? n.longValue()
                                : Long.parseLong(row[4].toString());
                        BigDecimal costoTotal = row[5] != null
                                ? new BigDecimal(row[5].toString()) : BigDecimal.ZERO;
                        BigDecimal costoAvg = row[6] != null
                                ? new BigDecimal(row[6].toString()) : BigDecimal.ZERO;
                        AlertaMaquinariaDTO alerta = null;
                        if (count > 3) {
                            alerta = new AlertaMaquinariaDTO(
                                    "MANTENIMIENTO_FRECUENTE", "ALTO",
                                    "La máquina tuvo " + count + " mantenimientos en el período — evaluar reemplazo");
                        } else if (count > 2) {
                            alerta = new AlertaMaquinariaDTO(
                                    "MANTENIMIENTO_FRECUENTE", "MEDIO",
                                    "La máquina tuvo " + count + " mantenimientos en el período — monitorear");
                        }
                        return new ReporteMaquinariaDTO(
                                maquinariaId, nombre, tipo, estado,
                                (int) count,
                                scale(costoTotal),
                                scale(costoAvg),
                                alerta
                        );
                    } catch (Exception e) {
                        throw new RuntimeException(
                                "Error mapeando fila de reporte maquinaria: " + e.getMessage(), e);
                    }
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ReporteManoObraDTO reporteManoObra(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);

        BigDecimal totalFijos = scale(manoObraQuery.sumaPorTipo(inicio, fin, TipoTrabajador.FIJO));
        BigDecimal totalTemporales = scale(manoObraQuery.sumaPorTipo(inicio, fin, TipoTrabajador.TEMPORAL));
        BigDecimal total = totalFijos.add(totalTemporales);

        BigDecimal pctFijos = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : totalFijos.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
        BigDecimal pctTemporales = total.compareTo(BigDecimal.ZERO) == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(100).subtract(pctFijos);

        List<ManoObraMensualQueryRow> filas = manoObraQuery.detallesMensuales(inicio, fin);
        Map<String, BigDecimal[]> porMes = new LinkedHashMap<>();
        for (ManoObraMensualQueryRow fila : filas) {
            String key = fila.anio() + "-" + fila.mes();
            porMes.putIfAbsent(key, new BigDecimal[]{fila.anio().toString().isEmpty()
                    ? BigDecimal.ZERO : BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
            BigDecimal[] vals = porMes.get(key);
            // vals[0] = anio ref, vals[1] = fijos, vals[2] = temporales
            if (fila.tipo() == TipoTrabajador.FIJO) {
                vals[1] = fila.monto();
            } else {
                vals[2] = fila.monto();
            }
        }

        Map<String, int[]> metadatos = new LinkedHashMap<>();
        for (ManoObraMensualQueryRow fila : filas) {
            String key = fila.anio() + "-" + fila.mes();
            metadatos.putIfAbsent(key, new int[]{fila.anio(), fila.mes()});
        }

        List<ManoObraMensualDTO> detalle = metadatos.entrySet().stream()
                .map(e -> {
                    String key = e.getKey();
                    int[] meta = e.getValue();
                    BigDecimal[] vals = porMes.getOrDefault(key,
                            new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO});
                    BigDecimal fijosM = scale(vals[1]);
                    BigDecimal temporalesM = scale(vals[2]);
                    return new ManoObraMensualDTO(
                            meta[0], meta[1], fijosM, temporalesM,
                            fijosM.add(temporalesM));
                })
                .toList();

        return new ReporteManoObraDTO(
                totalFijos, totalTemporales, total,
                pctFijos, pctTemporales, detalle);
    }

    @Transactional(readOnly = true)
    public ReporteCanalesDTO reporteCanales(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);

        BigDecimal kgGranel = scale(canalesQuery.totalKgGranel(inicio, fin));
        BigDecimal granelMayorista = scale(canalesQuery.ingresoGranelMayorista(inicio, fin));
        BigDecimal granelMinorista = scale(canalesQuery.ingresoGranelMinorista(inicio, fin));
        BigDecimal totalGranel = granelMayorista.add(granelMinorista);

        CanalGranelDTO granel = new CanalGranelDTO(
                kgGranel, totalGranel, granelMayorista, granelMinorista);

        List<CanalPresentacionDTO> presentaciones = canalesQuery
                .detallesPorPresentacion(inicio, fin).stream()
                .map(r -> new CanalPresentacionDTO(
                        r.presentacionNombre(),
                        r.gramaje(),
                        r.totalUnidades(),
                        r.ingresoMayorista().add(r.ingresoMinorista()),
                        scale(r.ingresoMayorista()),
                        scale(r.ingresoMinorista())))
                .toList();

        BigDecimal totalPresentaciones = presentaciones.stream()
                .map(CanalPresentacionDTO::ingresoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ReporteCanalesDTO(
                granel, presentaciones,
                totalGranel, totalPresentaciones,
                totalGranel.add(totalPresentaciones));
    }

    @Transactional(readOnly = true)
    public List<ReporteTendenciaDTO> reporteTendencia(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);

        List<EvolucionMensualDTO> evolucion = ventasQuery.evolucionMensual(inicio, fin);

        List<ReporteTendenciaDTO> resultado = new ArrayList<>();
        BigDecimal gananciaMesAnterior = null;

        for (EvolucionMensualDTO mes : evolucion) {
            LocalDate inicioMes = LocalDate.of(mes.anio(), mes.mes(), 1);
            LocalDate finMes = inicioMes.withDayOfMonth(inicioMes.lengthOfMonth());

            BigDecimal gastosInsumos = gastosQuery.sumaGastosInsumos(inicioMes, finMes);
            BigDecimal gastosMantenimiento = gastosQuery.sumaGastosMantenimiento(inicioMes, finMes);
            BigDecimal gastosManoObra = gastosQuery.sumaGastosManoObra(inicioMes, finMes);
            BigDecimal gastos = scale(gastosInsumos.add(gastosMantenimiento).add(gastosManoObra));
            BigDecimal ingresos = scale(mes.ingresoTotal());
            BigDecimal ganancia = scale(ingresos.subtract(gastos));

            BigDecimal variacion = null;
            if (gananciaMesAnterior != null && gananciaMesAnterior.compareTo(BigDecimal.ZERO) != 0) {
                variacion = ganancia.subtract(gananciaMesAnterior)
                        .multiply(BigDecimal.valueOf(100))
                        .divide(gananciaMesAnterior.abs(), 1, RoundingMode.HALF_UP);
            }

            String nombreMes = Month.of(mes.mes())
                    .getDisplayName(TextStyle.FULL, new Locale("es", "PE"));

            resultado.add(new ReporteTendenciaDTO(
                    mes.anio(), mes.mes(),
                    nombreMes + " " + mes.anio(),
                    ingresos, gastos, ganancia, variacion));

            gananciaMesAnterior = ganancia;
        }

        return resultado;
    }

    @Transactional(readOnly = true)
    public List<MargenProductoDTO> margenPorProducto(LocalDate inicio, LocalDate fin) {
        validarRango(inicio, fin);

        List<VentasPorProductoDTO> porProducto = ventasQuery.ventasPorProducto(inicio, fin);
        if (porProducto.isEmpty()) return List.of();

        BigDecimal gastosInsumos = gastosQuery.sumaGastosInsumos(inicio, fin);
        BigDecimal gastosMantenimiento = gastosQuery.sumaGastosMantenimiento(inicio, fin);
        BigDecimal gastosManoObra = gastosQuery.sumaGastosManoObra(inicio, fin);
        BigDecimal gastosTotales = gastosInsumos.add(gastosMantenimiento).add(gastosManoObra);

        BigDecimal ingresoTotal = porProducto.stream()
                .map(VentasPorProductoDTO::ingresoTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (ingresoTotal.compareTo(BigDecimal.ZERO) == 0) return List.of();

        return porProducto.stream()
                .map(p -> {
                    BigDecimal pct = p.ingresoTotal()
                            .multiply(BigDecimal.valueOf(100))
                            .divide(ingresoTotal, 4, RoundingMode.HALF_UP);

                    BigDecimal gastoAsignado = gastosTotales
                            .multiply(pct)
                            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

                    BigDecimal margenNeto = scale(p.ingresoTotal().subtract(gastoAsignado));

                    BigDecimal margenPct = p.ingresoTotal().compareTo(BigDecimal.ZERO) == 0
                            ? BigDecimal.ZERO
                            : margenNeto
                            .multiply(BigDecimal.valueOf(100))
                            .divide(p.ingresoTotal(), 1, RoundingMode.HALF_UP);

                    return new MargenProductoDTO(
                            p.productoNombre(),
                            scale(p.ingresoTotal()),
                            scale(pct),
                            scale(gastoAsignado),
                            margenNeto,
                            margenPct,
                            "Aproximación: gastos distribuidos proporcionalmente al ingreso"
                    );
                })
                .toList();
    }

    private BigDecimal scale(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v.setScale(2, RoundingMode.HALF_UP);
    }

    private void validarRango(LocalDate inicio, LocalDate fin) {
        if (fin.isBefore(inicio)) {
            throw new ValidacionException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio");
        }
    }
}