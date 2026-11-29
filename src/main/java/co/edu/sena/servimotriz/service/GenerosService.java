package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Generos;
import co.edu.sena.servimotriz.repository.GenerosRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla generos (antes: GenerosDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class GenerosService {

    private final GenerosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public GenerosService(GenerosRepository repository) {
        this.repository = repository;
    }

    public Generos consultarGenero(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarGenero(Generos miRegistro) {
        try {
            miRegistro.setIdGenero(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Género: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarGenero(Generos miRegistro) {
        try {
            Generos existente = repository.findById(miRegistro.getIdGenero()).orElse(null);
            if (existente != null) {
                existente.setDescripcionGenero(miRegistro.getDescripcionGenero());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Género: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarGenero(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Género: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<Generos> listarGeneros() {
        return repository.findAllByOrderByIdGeneroAsc();
    }
}
