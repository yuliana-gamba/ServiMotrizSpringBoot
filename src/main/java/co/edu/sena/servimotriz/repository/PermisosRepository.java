package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.Permisos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Acceso a la tabla permisos (antes: PermisosDAO).
 */
@Repository
public interface PermisosRepository extends JpaRepository<Permisos, Integer> {
}
