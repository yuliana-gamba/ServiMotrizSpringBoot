package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.ServiciosRealizadosCabezas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

/**
 * Acceso a la tabla servicios_realizados_cabezas (antes: ServiciosRealizadosCabezasDAO).
 */
@Repository
public interface ServiciosRealizadosCabezasRepository extends JpaRepository<ServiciosRealizadosCabezas, Integer> {

    /** SELECT COALESCE(MAX(numero_Servicio), 0) + 1 FROM servicios_realizados_cabezas */
    @Query("select coalesce(max(c.numeroServicio), 0) + 1 from ServiciosRealizadosCabezas c")
    Integer siguienteNumeroServicio();
}
