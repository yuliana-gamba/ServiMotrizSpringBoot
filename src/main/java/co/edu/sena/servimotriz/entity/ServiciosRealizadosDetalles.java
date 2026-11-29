package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

/**
 * Entidad de la tabla "servicios_realizados_detalles" (en NetBeans era la clase Modelo.ServiciosRealizadosDetalles).
 */
@Entity
@Table(name = "servicios_realizados_detalles")
public class ServiciosRealizadosDetalles {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_servicio_realizado_detalle")
    private Integer idServicioRealizadoDetalle;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "subtotal")
    private Double subtotal;

    @Column(name = "servicios_realizados_cabezas_id_servicio_realizado_cabeza")
    private Integer serviciosRealizadosCabezasIdServicioRealizadoCabeza;

    @Column(name = "tipos_de_servicios_id_tipo_de_servicio")
    private Integer tiposDeServiciosIdTipoDeServicio;

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
    public ServiciosRealizadosDetalles() {
    }

    public Integer getIdServicioRealizadoDetalle() {
        return idServicioRealizadoDetalle;
    }

    public void setIdServicioRealizadoDetalle(Integer idServicioRealizadoDetalle) {
        this.idServicioRealizadoDetalle = idServicioRealizadoDetalle;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }

    public Integer getServiciosRealizadosCabezasIdServicioRealizadoCabeza() {
        return serviciosRealizadosCabezasIdServicioRealizadoCabeza;
    }

    public void setServiciosRealizadosCabezasIdServicioRealizadoCabeza(Integer serviciosRealizadosCabezasIdServicioRealizadoCabeza) {
        this.serviciosRealizadosCabezasIdServicioRealizadoCabeza = serviciosRealizadosCabezasIdServicioRealizadoCabeza;
    }

    public Integer getTiposDeServiciosIdTipoDeServicio() {
        return tiposDeServiciosIdTipoDeServicio;
    }

    public void setTiposDeServiciosIdTipoDeServicio(Integer tiposDeServiciosIdTipoDeServicio) {
        this.tiposDeServiciosIdTipoDeServicio = tiposDeServiciosIdTipoDeServicio;
    }

}
