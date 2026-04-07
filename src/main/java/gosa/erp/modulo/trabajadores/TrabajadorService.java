package gosa.erp.modulo.trabajadores;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrabajadorService {

    private final TrabajadorRepository trabajadorRepository;

    @Transactional(readOnly = true)
    public List<TrabajadorResponse> listar() {
        return trabajadorRepository.findByActivoTrueOrderByNombreAsc()
                .stream().map(TrabajadorResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<TrabajadorResponse> listarPorTipo(TipoTrabajador tipo) {
        return trabajadorRepository.findByTipoAndActivoTrueOrderByNombreAsc(tipo)
                .stream().map(TrabajadorResponse::from).toList();
    }

    @Transactional
    public TrabajadorResponse crear(TrabajadorRequest request) {
        Trabajador trabajador = Trabajador.builder()
                .nombre(request.nombre().trim())
                .telefono(request.telefono())
                .tipo(request.tipo())
                .rol(request.tipo() == TipoTrabajador.FIJO ? request.rol() : null)
                .fechaIngreso(request.fechaIngreso())
                .activo(true)
                .build();
        return TrabajadorResponse.from(trabajadorRepository.save(trabajador));
    }

    @Transactional
    public TrabajadorResponse desactivar(Long id) {
        Trabajador trabajador = buscar(id);
        trabajador.setActivo(false);
        return TrabajadorResponse.from(trabajadorRepository.save(trabajador));
    }

    @Transactional(readOnly = true)
    public Trabajador buscar(Long id) {
        return trabajadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Trabajador", id));
    }
}
