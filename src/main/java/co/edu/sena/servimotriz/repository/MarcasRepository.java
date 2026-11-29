package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.Marcas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla marcas (antes: MarcasDAO).
 */
@Repository
public interface MarcasRepository extends JpaRepository<Marcas, Integer> {

    List<Marcas> findAllByOrderByDescripcionMarcaAsc();
}
