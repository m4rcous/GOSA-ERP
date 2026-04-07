package gosa.erp.modulo.maquinaria;

import gosa.erp.shared.exception.RecursoNoEncontradoException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaquinariaService {

    private final MaquinariaRepository maquinariaRepository;
    private final MantenimientoRepository mantenimientoRepository;

    @Transactional(readOnly = true)
    public List<MaquinariaResponse> listar() {
        return maquinariaRepository.findAllByOrderByNombreAsc()
                .stream()
                .map(MaquinariaResponse::from)
                .toList();
    }

    @Transactional
    public MaquinariaResponse registrar(MaquinariaRequest request) {
        Maquinaria maquinaria = Maquinaria.builder()
                .nombre(request.nombre().trim())
                .tipo(request.tipo().trim())
                .estado(request.estado())
                .fechaAdquisicion(request.fechaAdquisicion())
                .build();

        return MaquinariaResponse.from(maquinariaRepository.save(maquinaria));
    }

    @Transactional(readOnly = true)
    public Page<MantenimientoResponse> listarMantenimientos(Long maquinariaId, Pageable pageable) {
        if (!maquinariaRepository.existsById(maquinariaId)) {
            throw new RecursoNoEncontradoException("Maquinaria", maquinariaId);
        }
        return mantenimientoRepository.findByMaquinariaIdOrderByFechaDesc(maquinariaId, pageable)
                .map(MantenimientoResponse::from);
    }

    @Transactional
    public MantenimientoResponse registrarMantenimiento(Long maquinariaId,
                                                        MantenimientoRequest request) {
        Maquinaria maquinaria = maquinariaRepository.findById(maquinariaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Maquinaria", maquinariaId));

        Mantenimiento mantenimiento = Mantenimiento.builder()
                .fecha(request.fecha())
                .maquinaria(maquinaria)
                .descripcion(request.descripcion().trim())
                .costo(request.costo())
                .build();

        return MantenimientoResponse.from(mantenimientoRepository.save(mantenimiento));
    }
}
