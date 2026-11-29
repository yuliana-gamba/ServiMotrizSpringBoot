package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.RolesHasPermisos;
import co.edu.sena.servimotriz.repository.RolesHasPermisosRepository;
import org.springframework.stereotype.Service;

/**
 * Lógica de la tabla roles_has_permisos (antes: RolesHasPermisosDAO).
 * Su llave primaria es compuesta: roles_id_rol + permisos_id_permiso.
 */
@Service
public class RolesHasPermisosService {

    private final RolesHasPermisosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public RolesHasPermisosService(RolesHasPermisosRepository repository) {
        this.repository = repository;
    }

    public RolesHasPermisos consultarRolHasPermiso(int rolesIdRol, int permisosIdPermiso) {
        return repository.findById(new RolesHasPermisos.Llave(rolesIdRol, permisosIdPermiso)).orElse(null);
    }

    public boolean insertarRolHasPermiso(RolesHasPermisos miRelacion) {
        try {
            // Si la relación ya existe, MySQL rechazaba el INSERT (llave duplicada): se mantiene igual.
            if (repository.existsById(new RolesHasPermisos.Llave(
                    miRelacion.getRolesIdRol(), miRelacion.getPermisosIdPermiso()))) {
                System.out.println("Error al Insertar Rol-Permiso: la relación ya existe");
                return false;
            }
            repository.save(miRelacion);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Rol-Permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarRolHasPermiso(int rolAnterior, int permisoAnterior, int nuevoRol, int nuevoPermiso) {
        try {
            repository.actualizarLlave(rolAnterior, permisoAnterior, nuevoRol, nuevoPermiso);
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Rol-Permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarRolesHasPermisos(int rolesIdRol, int permisosIdPermiso) {
        try {
            repository.deleteById(new RolesHasPermisos.Llave(rolesIdRol, permisosIdPermiso));
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Rol-Permiso: " + e.getMessage());
            return false;
        }
    }
}
