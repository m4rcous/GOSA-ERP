package gosa.erp.modulo.maquinaria;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MaquinariaRepository extends JpaRepository<Maquinaria, Long> {

    List<Maquinaria> findAllByOrderByNombreAsc();
}
