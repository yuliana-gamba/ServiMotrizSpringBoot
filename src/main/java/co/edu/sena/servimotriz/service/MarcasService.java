package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.Marcas;
import co.edu.sena.servimotriz.repository.MarcasRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla marcas (antes: MarcasDAO).
 * Cada método devuelve lo mismo que devolvía el DAO: el objeto (o null) en las consultas y
 * true/false en insertar, actualizar y eliminar.
 */
@Service
public class MarcasService {

    private final MarcasRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public MarcasService(MarcasRepository repository) {
        this.repository = repository;
    }

    public Marcas consultarMarca(int id) {
        return repository.findById(id).orElse(null);
    }

    public boolean insertarMarca(Marcas miRegistro) {
        try {
            miRegistro.setIdMarca(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miRegistro);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Marca: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarMarca(Marcas miRegistro) {
        try {
            Marcas existente = repository.findById(miRegistro.getIdMarca()).orElse(null);
            if (existente != null) {
                existente.setDescripcionMarca(miRegistro.getDescripcionMarca());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Marca: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarMarca(int id) {
        try {
            repository.deleteById(id);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Marca: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los registros, para desplegables en formularios. */
    public List<Marcas> listarMarcas() {
        return repository.findAllByOrderByDescripcionMarcaAsc();
    }
}
