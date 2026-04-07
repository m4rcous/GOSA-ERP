package gosa.erp.modulo.compras;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CompraService {

    private final CompraInsumoRepository compraInsumoRepository;

    @Transactional(readOnly = true)
    public Page<CompraResponse> listar(Pageable pageable) {
        return compraInsumoRepository.findAllByOrderByFechaDesc(pageable)
                .map(CompraResponse::from);
    }

    @Transactional
    public CompraResponse registrar(CompraRequest request) {
        BigDecimal total = request.cantidad()
                .multiply(request.precioUnitario())
                .setScale(2, RoundingMode.HALF_UP);

        CompraInsumo compra = CompraInsumo.builder()
                .fecha(request.fecha())
                .tipoInsumo(request.tipoInsumo())
                .descripcion(request.descripcion().trim())
                .cantidad(request.cantidad())
                .precioUnitario(request.precioUnitario())
                .proveedor(request.proveedor())
                .total(total)
                .build();

        return CompraResponse.from(compraInsumoRepository.save(compra));
    }
}
