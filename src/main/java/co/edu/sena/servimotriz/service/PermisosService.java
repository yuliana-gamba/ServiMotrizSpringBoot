package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Permisos;
import co.edu.sena.servimotriz.repository.PermisosRepository;
import org.springframework.stereotype.Service;


@Service
public class PermisosService {

    private final PermisosRepository repository;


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
