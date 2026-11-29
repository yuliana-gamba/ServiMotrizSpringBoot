package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.dto.VehiculoConMarca;
import co.edu.sena.servimotriz.entity.Vehiculos;
import co.edu.sena.servimotriz.repository.VehiculosRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Lógica de la tabla vehiculos (antes: VehiculosDAO).
 */
@Service
public class VehiculosService {

    private final VehiculosRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public VehiculosService(VehiculosRepository repository) {
        this.repository = repository;
    }

    public Vehiculos consultarVehiculo(int idVehiculo) {
        return repository.findById(idVehiculo).orElse(null);
    }

    public boolean insertarVehiculo(Vehiculos miVehiculo) {
        try {
            miVehiculo.setIdVehiculo(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miVehiculo);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Vehículo: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarVehiculo(Vehiculos miVehiculo) {
        try {
            Vehiculos existente = repository.findById(miVehiculo.getIdVehiculo()).orElse(null);
            if (existente != null) {
                existente.setFechaRegVehi(miVehiculo.getFechaRegVehi());
                existente.setColor(miVehiculo.getColor());
                existente.setModelo(miVehiculo.getModelo());
                existente.setPlaca(miVehiculo.getPlaca());
                existente.setMarcasIdMarca(miVehiculo.getMarcasIdMarca());
                existente.setUsuariosIdUsuario(miVehiculo.getUsuariosIdUsuario());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Vehículo: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarVehiculo(int idVehiculo) {
        try {
            repository.deleteById(idVehiculo);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Vehículo: " + e.getMessage());
            return false;
        }
    }

    /** Lista todos los vehículos (ordenados por placa), para el desplegable del reporte y de servicios. */
    public List<Vehiculos> listarVehiculos() {
        return repository.findAllByOrderByPlacaAsc();
    }

    /** Lista los vehículos con el nombre de su marca, para la pantalla de Vehículos. */
    public List<VehiculoConMarca> listarVehiculosConMarca() {
        return repository.listarConMarca();
    }

    /** true si ya hay OTRO vehículo con esa placa (excluirId = el que se está editando, o 0 al crear). */
    public boolean existePlaca(String placa, int excluirId) {
        try {
            return repository.existsByPlacaAndIdVehiculoNot(placa, excluirId);
        } catch (Exception e) {
            System.out.println("Error al verificar la placa: " + e.getMessage());
            return false;
        }
    }
}
