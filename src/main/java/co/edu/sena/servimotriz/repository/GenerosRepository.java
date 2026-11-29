package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.Generos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla generos (antes: GenerosDAO).
 */
@Repository
public interface GenerosRepository extends JpaRepository<Generos, Integer> {

    List<Generos> findAllByOrderByIdGeneroAsc();
}
