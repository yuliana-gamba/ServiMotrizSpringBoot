package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.TiposIdentificaciones;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TiposIdentificacionesRepository extends JpaRepository<TiposIdentificaciones, Integer> {

    List<TiposIdentificaciones> findAllByOrderByIdTipoIdentificacionAsc();
}
