package co.edu.sena.servimotriz.repository;

import co.edu.sena.servimotriz.dto.ReporteServicioFila;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Consulta del reporte de servicios realizados (la que hacía generarReporte en
 * ServiciosRealizadosCabezasDAO), con filtros opcionales: los que lleguen null no se aplican.
 * Es la misma consulta SQL de tu proyecto de NetBeans.
 */
@Repository
public class ReporteServiciosRepository {

    @PersistenceContext
    private EntityManager entityManager;

    @SuppressWarnings("unchecked")
    public List<ReporteServicioFila> generarReporte(LocalDate fechaInicio, LocalDate fechaFin,
            Integer vehiculoId, Integer tipoServicioId, Integer mecanicoId) {

        StringBuilder sql = new StringBuilder(
                "SELECT c.id_servicio_realizado_cabeza, c.fecha_servicio, c.numero_Servicio, "
                + "c.descripcion, c.total, mp.descripcion_medio_pago, v.placa, m.descripcion_marca, "
                + "u.nombre AS mecanico_nombre, u.apellido AS mecanico_apellido "
                + "FROM servicios_realizados_cabezas c "
                + "JOIN vehiculos v ON c.vehiculos_id_vehiculo = v.id_vehiculo "
                + "JOIN marcas m ON v.marcas_id_marca = m.id_marca "
                + "JOIN medios_pagos mp ON c.medios_pagos_id_medio_pago = mp.id_medio_pago "
                + "LEFT JOIN usuarios u ON c.usuarios_id_usuario = u.id_usuario "
                + "WHERE 1 = 1 ");

        if (fechaInicio != null) {
            sql.append("AND c.fecha_servicio >= :fechaInicio ");
        }
        if (fechaFin != null) {
            sql.append("AND c.fecha_servicio <= :fechaFin ");
        }
        if (vehiculoId != null) {
            sql.append("AND c.vehiculos_id_vehiculo = :vehiculoId ");
        }
        if (mecanicoId != null) {
            sql.append("AND c.usuarios_id_usuario = :mecanicoId ");
        }
        if (tipoServicioId != null) {
            sql.append("AND c.id_servicio_realizado_cabeza IN (SELECT servicios_realizados_cabezas_id_servicio_realizado_cabeza "
                    + "FROM servicios_realizados_detalles WHERE tipos_de_servicios_id_tipo_de_servicio = :tipoServicioId) ");
        }
        sql.append("ORDER BY c.fecha_servicio DESC");

        Query query = entityManager.createNativeQuery(sql.toString());
        if (fechaInicio != null) {
            query.setParameter("fechaInicio", fechaInicio);
        }
        if (fechaFin != null) {
            query.setParameter("fechaFin", fechaFin);
        }
        if (vehiculoId != null) {
            query.setParameter("vehiculoId", vehiculoId);
        }
        if (mecanicoId != null) {
            query.setParameter("mecanicoId", mecanicoId);
        }
        if (tipoServicioId != null) {
            query.setParameter("tipoServicioId", tipoServicioId);
        }

        List<ReporteServicioFila> filas = new ArrayList<>();
        for (Object[] r : (List<Object[]>) query.getResultList()) {
            ReporteServicioFila fila = new ReporteServicioFila();
            fila.setIdServicioRealizadoCabeza(((Number) r[0]).intValue());
            fila.setFechaServicio(aLocalDate(r[1]));
            fila.setNumeroServicio(((Number) r[2]).intValue());
            fila.setDescripcion((String) r[3]);
            fila.setTotal(((Number) r[4]).doubleValue());
            fila.setMedioPago((String) r[5]);
            fila.setVehiculoPlaca((String) r[6]);
            fila.setVehiculoMarca((String) r[7]);

            String nombreMecanico = (String) r[8];
            if (nombreMecanico != null) {
                fila.setMecanicoNombre(nombreMecanico + " " + r[9]);
            }
            filas.add(fila);
        }
        return filas;
    }

    /** Convierte la fecha que devuelve MySQL (según el driver puede venir como java.sql.Date) a LocalDate. */
    private LocalDate aLocalDate(Object valor) {
        if (valor == null) {
            return null;
        }
        if (valor instanceof LocalDate) {
            return (LocalDate) valor;
        }
        if (valor instanceof java.sql.Date) {
            return ((java.sql.Date) valor).toLocalDate();
        }
        if (valor instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) valor).getTime()).toLocalDate();
        }
        return LocalDate.parse(valor.toString());
    }
}
