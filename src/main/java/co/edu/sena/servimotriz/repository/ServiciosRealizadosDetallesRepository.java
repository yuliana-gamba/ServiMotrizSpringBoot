package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.ServiciosRealizadosDetalles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a la tabla servicios_realizados_detalles (antes: ServiciosRealizadosDetallesDAO).
 */
@Repository
public interface ServiciosRealizadosDetallesRepository extends JpaRepository<ServiciosRealizadosDetalles, Integer> {
}
