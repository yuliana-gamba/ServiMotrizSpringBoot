package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.TiposIdentificaciones;
import co.edu.sena.servimotriz.repository.TiposIdentificacionesRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla tipos_identificaciones (antes: TiposIdentificacionesDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class TiposIdentificacionesService {

    private final TiposIdentificacionesRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public TiposIdentificacionesService(TiposIdentificacionesRepository repository) {
        this.repository = repository;
    }

    public TiposIdentificaciones consultarTipoIdentificacion(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarTipoIdentificacion(TiposIdentificaciones miRegistro) {
        try {
            miRegistro.setIdTipoIdentificacion(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Tipo de Identificación: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarTipoIdentificacion(TiposIdentificaciones miRegistro) {
        try {
            TiposIdentificaciones existente = repository.findById(miRegistro.getIdTipoIdentificacion()).orElse(null);
            if (existente != null) {
                existente.setDescripcionTipoIdentificacion(miRegistro.getDescripcionTipoIdentificacion());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Tipo de Identificación: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarTipoIdentificacion(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Tipo de Identificación: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<TiposIdentificaciones> listarTiposIdentificacion() {
        return repository.findAllByOrderByIdTipoIdentificacionAsc();
    }
}
