package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Permisos;
import co.edu.sena.servimotriz.repository.PermisosRepository;
import org.springframework.stereotype.Service;

/**
 * Lógica de la tabla permisos (antes: PermisosDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class PermisosService {

    private final PermisosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public PermisosService(PermisosRepository repository) {
        this.repository = repository;
    }

    public Permisos consultarPermiso(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarPermiso(Permisos miRegistro) {
        try {
            miRegistro.setIdPermiso(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarPermiso(Permisos miRegistro) {
        try {
            Permisos existente = repository.findById(miRegistro.getIdPermiso()).orElse(null);
            if (existente != null) {
                existente.setDescripcionPermiso(miRegistro.getDescripcionPermiso());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Permiso: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarPermiso(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Permiso: " + e.getMessage());
            return false;
        }
    }
}
