package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.Roles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Acceso a la tabla roles (antes: RolesDAO).
 */
@Repository
public interface RolesRepository extends JpaRepository<Roles, Integer> {

    List<Roles> findAllByOrderByIdRolAsc();
}
