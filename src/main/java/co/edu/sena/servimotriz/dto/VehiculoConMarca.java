package co.edu.sena.servimotriz.dto;

import java.time.LocalDate;

/**
 * Vehículo con el nombre de su marca (viene del JOIN con marcas). En NetBeans era Modelo.Vehiculos
 * con el campo extra descripcionMarca, "solo para mostrar en pantalla".
 */
public class VehiculoConMarca {

    private Integer idVehiculo;
    private LocalDate fechaRegVehi;
    private String color;
    private String modelo;
    private String placa;
    private Integer marcasIdMarca;
    private Integer usuariosIdUsuario;
    private String descripcionMarca;

    public VehiculoConMarca(Integer idVehiculo, LocalDate fechaRegVehi, String color, String modelo, String placa, Integer marcasIdMarca, Integer usuariosIdUsuario, String descripcionMarca) {
        this.idVehiculo = idVehiculo;
        this.fechaRegVehi = fechaRegVehi;
        this.color = color;
        this.modelo = modelo;
        this.placa = placa;
        this.marcasIdMarca = marcasIdMarca;
        this.usuariosIdUsuario = usuariosIdUsuario;
        this.descripcionMarca = descripcionMarca;
    }

    public Integer getIdVehiculo() {
        return idVehiculo;
    }

    public LocalDate getFechaRegVehi() {
        return fechaRegVehi;
    }

    public String getColor() {
        return color;
    }

    public String getModelo() {
        return modelo;
    }

    public String getPlaca() {
        return placa;
    }

    public Integer getMarcasIdMarca() {
        return marcasIdMarca;
    }

    public Integer getUsuariosIdUsuario() {
        return usuariosIdUsuario;
    }

    public String getDescripcionMarca() {
        return descripcionMarca;
    }

}
