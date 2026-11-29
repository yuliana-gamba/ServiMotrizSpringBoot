package co.edu.sena.servimotriz.service;

import co.edu.sena.servimotriz.dto.ReporteServicioFila;
import co.edu.sena.servimotriz.entity.ServiciosRealizadosCabezas;
import co.edu.sena.servimotriz.entity.ServiciosRealizadosDetalles;
import co.edu.sena.servimotriz.entity.TiposDeServicios;
import co.edu.sena.servimotriz.repository.ReporteServiciosRepository;
import co.edu.sena.servimotriz.repository.ServiciosRealizadosCabezasRepository;
import co.edu.sena.servimotriz.repository.ServiciosRealizadosDetallesRepository;
import co.edu.sena.servimotriz.repository.TiposDeServiciosRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.List;

/**
 * Lógica de la tabla servicios_realizados_cabezas (antes: ServiciosRealizadosCabezasDAO):
 * CRUD básico, reporte de servicios y registro completo (cabecera + detalles).
 */
@Service
public class ServiciosRealizadosCabezasService {

    private final ServiciosRealizadosCabezasRepository cabezasRepository;
    private final ServiciosRealizadosDetallesRepository detallesRepository;
    private final TiposDeServiciosRepository tiposDeServiciosRepository;
    private final ReporteServiciosRepository reporteRepository;
    private final TransactionTemplate transactionTemplate;

    // Inyección por constructor: Spring entrega aquí los repositorios y el administrador de transacciones.
    public ServiciosRealizadosCabezasService(ServiciosRealizadosCabezasRepository cabezasRepository,
            ServiciosRealizadosDetallesRepository detallesRepository,
            TiposDeServiciosRepository tiposDeServiciosRepository,
            ReporteServiciosRepository reporteRepository,
            PlatformTransactionManager transactionManager) {
        this.cabezasRepository = cabezasRepository;
        this.detallesRepository = detallesRepository;
        this.tiposDeServiciosRepository = tiposDeServiciosRepository;
        this.reporteRepository = reporteRepository;
        // Reemplaza a conn.setAutoCommit(false) / commit() / rollback() del DAO.
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public ServiciosRealizadosCabezas consultarServicioRealizadoCabeza(int idServicioCabeza) {
        return cabezasRepository.findById(idServicioCabeza).orElse(null);
    }

    public boolean insertarServicioRealizadoCabeza(ServiciosRealizadosCabezas miServicioCabeza) {
        try {
            miServicioCabeza.setIdServicioRealizadoCabeza(null); // el id lo genera MySQL (AUTO_INCREMENT)
            cabezasRepository.save(miServicioCabeza);
            System.out.println("Dato Insertado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Insertar Encabezado de Servicio: " + e.getMessage());
            return false;
        }
    }

    /** Igual que el UPDATE del DAO: no modifica la columna usuarios_id_usuario (el mecánico). */
    public boolean actualizarServicioRealizadoCabeza(ServiciosRealizadosCabezas miServicioCabeza) {
        try {
            ServiciosRealizadosCabezas existente =
                    cabezasRepository.findById(miServicioCabeza.getIdServicioRealizadoCabeza()).orElse(null);
            if (existente != null) {
                existente.setFechaServicio(miServicioCabeza.getFechaServicio());
                existente.setNumeroServicio(miServicioCabeza.getNumeroServicio());
                existente.setDescripcion(miServicioCabeza.getDescripcion());
                existente.setTotal(miServicioCabeza.getTotal());
                existente.setNumeroRefPago(miServicioCabeza.getNumeroRefPago());
                existente.setVehiculosIdVehiculo(miServicioCabeza.getVehiculosIdVehiculo());
                existente.setMediosPagosIdMedioPago(miServicioCabeza.getMediosPagosIdMedioPago());
                cabezasRepository.save(existente);
            }
            System.out.println("Dato Actualizado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Actualizar Encabezado de Servicio: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminarServicioRealizadoCabeza(int idServicioCabeza) {
        try {
            cabezasRepository.deleteById(idServicioCabeza);
            System.out.println("Dato Eliminado");
            return true;
        } catch (Exception e) {
            System.out.println("Error al Eliminar Encabezado de Servicio: " + e.getMessage());
            return false;
        }
    }

    /**
     * Genera el reporte de servicios realizados, con filtros opcionales
     * (pasa null en los que no quieras aplicar). Trae ya el nombre de la
     * marca, la placa, el medio de pago y el mecánico (si se registró).
     */
    public List<ReporteServicioFila> generarReporte(LocalDate fechaInicio, LocalDate fechaFin,
            Integer vehiculoId, Integer tipoServicioId, Integer mecanicoId) {
        try {
            return reporteRepository.generarReporte(fechaInicio, fechaFin, vehiculoId, tipoServicioId, mecanicoId);
        } catch (Exception e) {
            System.out.println("Error al generar el reporte de servicios: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    /**
     * Registra un servicio completo (cabecera + detalles) en UNA sola transacción:
     * o se guarda todo o no se guarda nada.
     *
     * Los precios NO vienen del formulario: se leen de tipos_de_servicios en el servidor,
     * y el total se calcula sumando valor x cantidad.
     * El número de servicio es consecutivo (último + 1).
     *
     * @param items lista de pares {idTipoServicio, cantidad}
     * @return id de la cabecera creada, o -1 si algo falló
     */
    public int registrarServicioCompleto(LocalDate fecha, String descripcion, String numeroRefPago,
            int vehiculoId, int medioPagoId, int mecanicoId, List<int[]> items) {

        if (items == null || items.isEmpty()) {
            return -1;
        }

        try {
            // Si dentro del bloque ocurre cualquier error, se deshace TODO (rollback automático).
            Integer idCabeza = transactionTemplate.execute(status -> {

                // 1. Precios reales desde la base de datos + total
                double total = 0;
                double[] subtotales = new double[items.size()];
                for (int i = 0; i < items.size(); i++) {
                    int idTipo = items.get(i)[0];
                    TiposDeServicios tipo = tiposDeServiciosRepository.findById(idTipo)
                            .orElseThrow(() -> new IllegalStateException("Tipo de servicio inexistente: " + idTipo));
                    double valor = tipo.getValor() == null ? 0 : tipo.getValor();
                    subtotales[i] = valor * items.get(i)[1];
                    total += subtotales[i];
                }

                // 2. Número consecutivo
                Integer numero = cabezasRepository.siguienteNumeroServicio();

                // 3. Cabecera
                ServiciosRealizadosCabezas cabeza = new ServiciosRealizadosCabezas();
                cabeza.setFechaServicio(fecha);
                cabeza.setNumeroServicio(numero == null ? 1 : numero);
                cabeza.setDescripcion(descripcion);
                cabeza.setTotal(total);
                cabeza.setNumeroRefPago(numeroRefPago);
                cabeza.setVehiculosIdVehiculo(vehiculoId);
                cabeza.setMediosPagosIdMedioPago(medioPagoId);
                cabeza.setUsuariosIdUsuario(mecanicoId);
                cabeza = cabezasRepository.save(cabeza);
                if (cabeza.getIdServicioRealizadoCabeza() == null) {
                    throw new IllegalStateException("No se obtuvo el id de la cabecera.");
                }

                // 4. Detalles
                for (int i = 0; i < items.size(); i++) {
                    ServiciosRealizadosDetalles detalle = new ServiciosRealizadosDetalles();
                    detalle.setCantidad(items.get(i)[1]);
                    detalle.setSubtotal(subtotales[i]);
                    detalle.setServiciosRealizadosCabezasIdServicioRealizadoCabeza(cabeza.getIdServicioRealizadoCabeza());
                    detalle.setTiposDeServiciosIdTipoDeServicio(items.get(i)[0]);
                    detallesRepository.save(detalle);
                }
                return cabeza.getIdServicioRealizadoCabeza();
            });
            return idCabeza == null ? -1 : idCabeza;

        } catch (Exception e) {
            System.out.println("Error al registrar el servicio completo: " + e.getMessage());
            return -1;
        }
    }
}
