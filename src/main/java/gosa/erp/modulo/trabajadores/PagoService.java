package gosa.erp.modulo.trabajadores;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import gosa.erp.shared.exception.ValidacionException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository       pagoRepository;
    private final TrabajadorRepository trabajadorRepository;

    @Transactional(readOnly = true)
    public Page<PagoResponse> listar(Pageable pageable) {
        return pagoRepository.findAllByOrderByFechaDesc(pageable)
                .map(PagoResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<PagoResponse> listarPorTrabajador(Long trabajadorId, Pageable pageable) {
        return pagoRepository.findByTrabajadorIdOrderByFechaDesc(trabajadorId, pageable)
                .map(PagoResponse::from);
    }

    @Transactional
    public PagoResponse registrar(PagoRequest request) {
        Trabajador trabajador = trabajadorRepository.findById(request.trabajadorId())
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Trabajador", request.trabajadorId()));

        if (request.desactivarAlPagar() &&
                trabajador.getTipo() != TipoTrabajador.TEMPORAL) {
            throw new ValidacionException(
                    "Solo se puede desactivar al pagar a trabajadores TEMPORALES");
        }

        Pago pago = Pago.builder()
                .trabajador(trabajador)
                .fecha(request.fecha())
                .actividad(request.actividad().trim())
                .monto(request.monto())
                .horasTrabajadas(request.horasTrabajadas())
                .metodoPago(request.metodoPago())
                .build();

        PagoResponse response = PagoResponse.from(pagoRepository.save(pago));

        if (request.desactivarAlPagar()) {
            trabajador.setActivo(false);
            trabajadorRepository.save(trabajador);
        }

        return response;
    }
}
