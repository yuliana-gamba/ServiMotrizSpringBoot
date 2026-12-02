package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.TiposIdentificaciones;
import co.edu.sena.servimotriz.repository.TiposIdentificacionesRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class TiposIdentificacionesService {

    private final TiposIdentificacionesRepository repository;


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


    public List<TiposIdentificaciones> listarTiposIdentificacion() {
        return repository.findAllByOrderByIdTipoIdentificacionAsc();
    }
}
