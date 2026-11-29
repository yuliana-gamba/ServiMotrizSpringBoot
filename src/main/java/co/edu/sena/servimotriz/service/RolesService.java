package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Roles;
import co.edu.sena.servimotriz.repository.RolesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla roles (antes: RolesDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class RolesService {

    private final RolesRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public RolesService(RolesRepository repository) {
        this.repository = repository;
    }

    public Roles consultarRol(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarRol(Roles miRegistro) {
        try {
            miRegistro.setIdRol(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Rol: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarRol(Roles miRegistro) {
        try {
            Roles existente = repository.findById(miRegistro.getIdRol()).orElse(null);
            if (existente != null) {
                existente.setDescripcionRol(miRegistro.getDescripcionRol());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Rol: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarRol(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Rol: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<Roles> listarRoles() {
        return repository.findAllByOrderByIdRolAsc();
    }
}
