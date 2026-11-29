package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.TiposDeServicios;
import co.edu.sena.servimotriz.repository.TiposDeServiciosRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla tipos_de_servicios (antes: TiposDeServiciosDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class TiposDeServiciosService {

    private final TiposDeServiciosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public TiposDeServiciosService(TiposDeServiciosRepository repository) {
        this.repository = repository;
    }

    public TiposDeServicios consultarTipoDeServicio(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarTipoDeServicio(TiposDeServicios miRegistro) {
        try {
            miRegistro.setIdTipoDeServicio(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Tipo de Servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarTipoDeServicio(TiposDeServicios miRegistro) {
        try {
            TiposDeServicios existente = repository.findById(miRegistro.getIdTipoDeServicio()).orElse(null);
            if (existente != null) {
                existente.setNombreServicioHacer(miRegistro.getNombreServicioHacer());
                existente.setValor(miRegistro.getValor());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Tipo de Servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarTipoDeServicio(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Tipo de Servicio: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<TiposDeServicios> listarTiposDeServicios() {
        return repository.findAllByOrderByNombreServicioHacerAsc();
    }
}
