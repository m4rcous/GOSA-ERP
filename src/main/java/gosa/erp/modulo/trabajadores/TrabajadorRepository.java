package gosa.erp.modulo.trabajadores;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {

    List<Trabajador> findByActivoTrueOrderByNombreAsc();

    List<Trabajador> findByTipoAndActivoTrueOrderByNombreAsc(TipoTrabajador tipo);
}
