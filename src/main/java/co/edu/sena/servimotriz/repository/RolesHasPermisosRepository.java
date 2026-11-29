package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.entity.RolesHasPermisos;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Acceso a la tabla roles_has_permisos (antes: RolesHasPermisosDAO).
 * Su llave primaria es compuesta: roles_id_rol + permisos_id_permiso.
 */
@Repository
public interface RolesHasPermisosRepository extends JpaRepository<RolesHasPermisos, RolesHasPermisos.Llave> {

    /** UPDATE de la llave completa, igual que ActualizarRolHasPermiso del DAO. */
    @Modifying
    @Transactional
    @Query(value = "UPDATE roles_has_permisos SET roles_id_rol = :nuevoRol, permisos_id_permiso = :nuevoPermiso "
            + "WHERE roles_id_rol = :rolAnterior AND permisos_id_permiso = :permisoAnterior", nativeQuery = true)
    int actualizarLlave(@Param("rolAnterior") int rolAnterior, @Param("permisoAnterior") int permisoAnterior,
            @Param("nuevoRol") int nuevoRol, @Param("nuevoPermiso") int nuevoPermiso);
}
