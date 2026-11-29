package co.edu.sena.servimotriz.dto;

import java.time.LocalDate;

/**
 * Una fila del reporte de servicios realizados (antes: Modelo.ReporteServicioFila).
 * Trae los datos ya "traducidos" (placa, marca, medio de pago, mecánico) en vez de solo los IDs.
 */
public class ReporteServicioFila {

    private int idServicioRealizadoCabeza;
    private LocalDate fechaServicio;
    private int numeroServicio;
    private String descripcion;
    private double total;
    private String medioPago;
    private String vehiculoPlaca;
    private String vehiculoMarca;
    private String mecanicoNombre;

    public ReporteServicioFila() {
    }

    public int getIdServicioRealizadoCabeza() {
        return idServicioRealizadoCabeza;
    }

    public void setIdServicioRealizadoCabeza(int idServicioRealizadoCabeza) {
        this.idServicioRealizadoCabeza = idServicioRealizadoCabeza;
    }

    public LocalDate getFechaServicio() {
        return fechaServicio;
    }

    public void setFechaServicio(LocalDate fechaServicio) {
        this.fechaServicio = fechaServicio;
    }

    public int getNumeroServicio() {
        return numeroServicio;
    }

    public void setNumeroServicio(int numeroServicio) {
        this.numeroServicio = numeroServicio;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago;
    }

    public String getVehiculoPlaca() {
        return vehiculoPlaca;
    }

    public void setVehiculoPlaca(String vehiculoPlaca) {
        this.vehiculoPlaca = vehiculoPlaca;
    }

    public String getVehiculoMarca() {
        return vehiculoMarca;
    }

    public void setVehiculoMarca(String vehiculoMarca) {
        this.vehiculoMarca = vehiculoMarca;
    }

    public String getMecanicoNombre() {
        return mecanicoNombre;
    }

    public void setMecanicoNombre(String mecanicoNombre) {
        this.mecanicoNombre = mecanicoNombre;
    }

}
