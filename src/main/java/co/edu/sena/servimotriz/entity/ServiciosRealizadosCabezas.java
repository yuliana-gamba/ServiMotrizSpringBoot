package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDate;

/**
 * Entidad de la tabla "servicios_realizados_cabezas" (en NetBeans era la clase Modelo.ServiciosRealizadosCabezas).
 */
@Entity
@Table(name = "servicios_realizados_cabezas")
public class ServiciosRealizadosCabezas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio_realizado_cabeza")
    private Integer idServicioRealizadoCabeza;

    @Column(name = "fecha_servicio")
    private LocalDate fechaServicio;

    @Column(name = "numero_Servicio")
    private Integer numeroServicio;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "total")
    private Double total;

    @Column(name = "numero_ref_pago")
    private String numeroRefPago;

    @Column(name = "vehiculos_id_vehiculo")
    private Integer vehiculosIdVehiculo;

    @Column(name = "medios_pagos_id_medio_pago")
    private Integer mediosPagosIdMedioPago;

    @Column(name = "usuarios_id_usuario")
    private Integer usuariosIdUsuario;

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
    public ServiciosRealizadosCabezas() {
    }

    public Integer getIdServicioRealizadoCabeza() {
        return idServicioRealizadoCabeza;
    }

    public void setIdServicioRealizadoCabeza(Integer idServicioRealizadoCabeza) {
        this.idServicioRealizadoCabeza = idServicioRealizadoCabeza;
    }

    public LocalDate getFechaServicio() {
        return fechaServicio;
    }

    public void setFechaServicio(LocalDate fechaServicio) {
        this.fechaServicio = fechaServicio;
    }

    public Integer getNumeroServicio() {
        return numeroServicio;
    }

    public void setNumeroServicio(Integer numeroServicio) {
        this.numeroServicio = numeroServicio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public Double getTotal() {
        return total;
    }

    public void setTotal(Double total) {
        this.total = total;
    }

    public String getNumeroRefPago() {
        return numeroRefPago;
    }

    public void setNumeroRefPago(String numeroRefPago) {
        this.numeroRefPago = numeroRefPago;
    }

    public Integer getVehiculosIdVehiculo() {
        return vehiculosIdVehiculo;
    }

    public void setVehiculosIdVehiculo(Integer vehiculosIdVehiculo) {
        this.vehiculosIdVehiculo = vehiculosIdVehiculo;
    }

    public Integer getMediosPagosIdMedioPago() {
        return mediosPagosIdMedioPago;
    }

    public void setMediosPagosIdMedioPago(Integer mediosPagosIdMedioPago) {
        this.mediosPagosIdMedioPago = mediosPagosIdMedioPago;
    }

    public Integer getUsuariosIdUsuario() {
        return usuariosIdUsuario;
    }

    public void setUsuariosIdUsuario(Integer usuariosIdUsuario) {
        this.usuariosIdUsuario = usuariosIdUsuario;
    }

}
