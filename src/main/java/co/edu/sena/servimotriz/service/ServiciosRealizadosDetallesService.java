package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.entity.ServiciosRealizadosDetalles;
import co.edu.sena.servimotriz.repository.ServiciosRealizadosDetallesRepository;
import org.springframework.stereotype.Service;

/**
 * Lógica de la tabla servicios_realizados_detalles (antes: ServiciosRealizadosDetallesDAO).
 */
@Service
public class ServiciosRealizadosDetallesService {

    private final ServiciosRealizadosDetallesRepository repository;

    // Inyección por constructor: Spring entrega aquí el repositorio ya creado.
    public ServiciosRealizadosDetallesService(ServiciosRealizadosDetallesRepository repository) {
        this.repository = repository;
    }

    public ServiciosRealizadosDetalles consultarServicioRealizadoDetalle(int idServicioDetalle) {
        return repository.findById(idServicioDetalle).orElse(null);
    }

    public boolean insertarServicioRealizadoDetalle(ServiciosRealizadosDetalles miServicioDetalle) {
        try {
            miServicioDetalle.setIdServicioRealizadoDetalle(null); // el id lo genera MySQL (AUTO_INCREMENT)
            repository.save(miServicioDetalle);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Detalle de Servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizarServicioRealizadoDetalle(ServiciosRealizadosDetalles miServicioDetalle) {
        try {
            ServiciosRealizadosDetalles existente =
                    repository.findById(miServicioDetalle.getIdServicioRealizadoDetalle()).orElse(null);
            if (existente != null) {
                existente.setCantidad(miServicioDetalle.getCantidad());
                existente.setSubtotal(miServicioDetalle.getSubtotal());
                existente.setServiciosRealizadosCabezasIdServicioRealizadoCabeza(
                        miServicioDetalle.getServiciosRealizadosCabezasIdServicioRealizadoCabeza());
                existente.setTiposDeServiciosIdTipoDeServicio(miServicioDetalle.getTiposDeServiciosIdTipoDeServicio());
                repository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Detalle de Servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarServicioRealizadoDetalle(int idServicioDetalle) {
        try {
            repository.deleteById(idServicioDetalle);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Detalle de Servicio: " + e.getMessage());
            return false;
        }
    }
}
