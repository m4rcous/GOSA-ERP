package gosa.erp.servicio.exportacion;

import gosa.erp.modulo.compras.CompraInsumo;
import gosa.erp.modulo.compras.CompraInsumoRepository;
import gosa.erp.modulo.maquinaria.Mantenimiento;
import gosa.erp.modulo.maquinaria.MantenimientoRepository;
import gosa.erp.modulo.trabajadores.Pago;
import gosa.erp.modulo.trabajadores.PagoRepository;
import gosa.erp.modulo.ventas.DetalleVenta;
import gosa.erp.modulo.ventas.Venta;
import gosa.erp.modulo.ventas.VentaRepository;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExportacionService {

    private final VentaRepository ventaRepository;
    private final CompraInsumoRepository compraInsumoRepository;
    private final MantenimientoRepository mantenimientoRepository;
    private final PagoRepository pagoRepository;
    private final GoogleDriveService googleDriveService;

    @Value("${app.export.temp-dir:/tmp/fundo-exports}")
    private String tempDir;

    @Transactional(readOnly = true)
    public ExportacionResponse exportar(ExportacionRequest request) {
        LocalDate inicio = request.inicio();
        LocalDate fin    = request.fin();

        if (fin.isBefore(inicio)) {
            throw new ValidacionException(
                    "La fecha de fin no puede ser anterior a la fecha de inicio");
        }

        byte[] excelBytes = generarExcel(inicio, fin);
        String nombreArchivo = generarNombreArchivo();

        return googleDriveService.subirArchivo(excelBytes, nombreArchivo);
    }

    byte[] generarExcel(LocalDate inicio, LocalDate fin) {
        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            CellStyle estiloEncabezado = crearEstiloEncabezado(workbook);
            CellStyle estiloFecha = crearEstiloFecha(workbook);
            CellStyle estiloNumero = crearEstiloNumero(workbook);

            crearHojaVentas(workbook, estiloEncabezado, estiloFecha, estiloNumero, inicio, fin);
            crearHojaCompras(workbook, estiloEncabezado, estiloFecha, estiloNumero, inicio, fin);
            crearHojaMantenimientos(workbook, estiloEncabezado, estiloFecha, estiloNumero, inicio, fin);
            crearHojaPagos(workbook, estiloEncabezado, estiloFecha, estiloNumero, inicio, fin);

            workbook.write(out);
            return out.toByteArray();

        } catch (IOException e) {
            throw new ExportacionException("Error al generar el archivo Excel: " + e.getMessage());
        }
    }

    String generarNombreArchivo() {
        return "fundo_reporte_" + LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE) + ".xlsx";
    }

    private void crearHojaVentas(XSSFWorkbook wb, CellStyle hdr, CellStyle fecha,
                                 CellStyle num, LocalDate inicio, LocalDate fin) {
        Sheet sheet = wb.createSheet("Ventas");
        String[] cols = {"ID Venta", "Fecha", "Tipo Venta", "# Pesadas", "Producto",
                "Categoría", "Comercialización", "Kg", "Precio/kg", "Subtotal", "Total Venta"};
        crearEncabezados(sheet.createRow(0), hdr, cols);

        List<Venta> ventas = ventaRepository.findByFechaBetweenOrderByFechaDesc(inicio, fin);
        int rowIdx = 1;
        for (Venta v : ventas) {
            for (gosa.erp.modulo.ventas.DetalleVenta d : v.getDetalles()) {
                Row row = sheet.createRow(rowIdx++);
                setCellString(row, 0, String.valueOf(v.getId()));
                setCellFecha(row, 1, v.getFecha(), fecha);
                setCellString(row, 2, v.getTipoVenta().name());
                setCellNumero(row, 3, java.math.BigDecimal.valueOf(v.getNumeroPesadas()), num);
                setCellString(row, 4, d.getCategoria().getProducto().getNombre());
                setCellString(row, 5, d.getCategoria().getNombre());
                setCellString(row, 6, d.getComercializacion().name());
                setCellNumero(row, 7, d.getKg(), num);
                setCellNumero(row, 8, d.getPrecioUnitario(), num);
                setCellNumero(row, 9, d.getSubtotal(), num);
                setCellNumero(row, 10, v.getPrecioTotal(), num);
            }
        }
        autosize(sheet, cols.length);
    }

    private void crearHojaCompras(XSSFWorkbook wb, CellStyle hdr, CellStyle fecha,
                                  CellStyle num, LocalDate inicio, LocalDate fin) {
        Sheet sheet = wb.createSheet("Compras");
        String[] cols = {"Fecha", "Tipo Insumo", "Descripción", "Cantidad",
                "Precio Unitario", "Proveedor", "Total"};
        crearEncabezados(sheet.createRow(0), hdr, cols);

        List<CompraInsumo> compras = compraInsumoRepository
                .findByFechaBetweenOrderByFechaDesc(inicio, fin);
        int rowIdx = 1;
        for (CompraInsumo c : compras) {
            Row row = sheet.createRow(rowIdx++);
            setCellFecha(row, 0, c.getFecha(), fecha);
            setCellString(row, 1, c.getTipoInsumo().name());
            setCellString(row, 2, c.getDescripcion());
            setCellNumero(row, 3, c.getCantidad(), num);
            setCellNumero(row, 4, c.getPrecioUnitario(), num);
            setCellString(row, 5, c.getProveedor());
            setCellNumero(row, 6, c.getTotal(), num);
        }
        autosize(sheet, cols.length);
    }

    private void crearHojaMantenimientos(XSSFWorkbook wb, CellStyle hdr, CellStyle fecha,
                                         CellStyle num, LocalDate inicio, LocalDate fin) {
        Sheet sheet = wb.createSheet("Mantenimientos");
        String[] cols = {"Fecha", "Maquinaria", "Descripción", "Costo"};
        crearEncabezados(sheet.createRow(0), hdr, cols);

        List<Mantenimiento> mantenimientos = mantenimientoRepository
                .findByFechaBetweenOrderByFechaDesc(inicio, fin);
        int rowIdx = 1;
        for (Mantenimiento m : mantenimientos) {
            Row row = sheet.createRow(rowIdx++);
            setCellFecha(row, 0, m.getFecha(), fecha);
            setCellString(row, 1, m.getMaquinaria().getNombre());
            setCellString(row, 2, m.getDescripcion());
            setCellNumero(row, 3, m.getCosto(), num);
        }
        autosize(sheet, cols.length);
    }

    private void crearHojaPagos(XSSFWorkbook wb, CellStyle hdr, CellStyle fecha,
                                CellStyle num, LocalDate inicio, LocalDate fin) {
        Sheet sheet = wb.createSheet("Pagos");
        String[] cols = {"Fecha", "Trabajador", "Actividad", "Monto",
                "Horas Trabajadas", "Método Pago"};
        crearEncabezados(sheet.createRow(0), hdr, cols);

        List<Pago> pagos = pagoRepository.findByFechaBetweenOrderByFechaDesc(inicio, fin);
        int rowIdx = 1;
        for (Pago p : pagos) {
            Row row = sheet.createRow(rowIdx++);
            setCellFecha(row, 0, p.getFecha(), fecha);
            setCellString(row, 1, p.getTrabajador().getNombre());
            setCellString(row, 2, p.getActividad());
            setCellNumero(row, 3, p.getMonto(), num);
            setCellNumeroOpcional(row, 4, p.getHorasTrabajadas(), num);
            setCellString(row, 5, p.getMetodoPago().name());
        }
        autosize(sheet, cols.length);
    }

    private void crearEncabezados(Row row, CellStyle estilo, String[] cols) {
        for (int i = 0; i < cols.length; i++) {
            Cell cell = row.createCell(i);
            cell.setCellValue(cols[i]);
            cell.setCellStyle(estilo);
        }
    }

    private void setCellFecha(Row row, int col, LocalDate valor, CellStyle estilo) {
        if (valor == null) { row.createCell(col); return; }
        Cell cell = row.createCell(col);
        cell.setCellValue(valor.format(DateTimeFormatter.ISO_LOCAL_DATE));
        cell.setCellStyle(estilo);
    }

    private void setCellString(Row row, int col, String valor) {
        Cell cell = row.createCell(col);
        cell.setCellValue(valor != null ? valor : "");
    }

    private void setCellNumero(Row row, int col, BigDecimal valor, CellStyle estilo) {
        Cell cell = row.createCell(col);
        if (valor != null) {
            cell.setCellValue(valor.doubleValue());
            cell.setCellStyle(estilo);
        }
    }

    private void setCellNumeroOpcional(Row row, int col, BigDecimal valor, CellStyle estilo) {
        if (valor == null) { row.createCell(col); return; }
        setCellNumero(row, col, valor, estilo);
    }

    private CellStyle crearEstiloEncabezado(Workbook wb) {
        CellStyle estilo = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        estilo.setFont(font);
        estilo.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return estilo;
    }

    private CellStyle crearEstiloFecha(Workbook wb) {
        CellStyle estilo = wb.createCellStyle();
        CreationHelper helper = wb.getCreationHelper();
        estilo.setDataFormat(helper.createDataFormat().getFormat("yyyy-mm-dd"));
        return estilo;
    }

    private CellStyle crearEstiloNumero(Workbook wb) {
        CellStyle estilo = wb.createCellStyle();
        CreationHelper helper = wb.getCreationHelper();
        estilo.setDataFormat(helper.createDataFormat().getFormat("#,##0.00"));
        return estilo;
    }

    private void autosize(Sheet sheet, int numCols) {
        for (int i = 0; i < numCols; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
