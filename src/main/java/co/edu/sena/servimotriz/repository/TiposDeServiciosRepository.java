package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.TiposDeServicios;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla tipos_de_servicios (antes: TiposDeServiciosDAO).
 */
@Repository
public interface TiposDeServiciosRepository extends JpaRepository<TiposDeServicios, Integer> {

    List<TiposDeServicios> findAllByOrderByNombreServicioHacerAsc();
}
