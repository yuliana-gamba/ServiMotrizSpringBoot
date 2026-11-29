package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDate;

/**
 * Entidad de la tabla "vehiculos" (en NetBeans era la clase Modelo.Vehiculos).
 */
@Entity
@Table(name = "vehiculos")
public class Vehiculos {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_vehiculo")
    private Integer idVehiculo;

    @Column(name = "fecha_reg_vehi")
    private LocalDate fechaRegVehi;

    @Column(name = "color")
    private String color;

    @Column(name = "modelo")
    private String modelo;

    @Column(name = "placa")
    private String placa;

    @Column(name = "marcas_id_marca")
    private Integer marcasIdMarca;

    @Column(name = "usuarios_id_usuario")
    private Integer usuariosIdUsuario;

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
    public Vehiculos() {
    }

    public Integer getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(Integer idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public LocalDate getFechaRegVehi() {
        return fechaRegVehi;
    }

    public void setFechaRegVehi(LocalDate fechaRegVehi) {
        this.fechaRegVehi = fechaRegVehi;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public Integer getMarcasIdMarca() {
        return marcasIdMarca;
    }

    public void setMarcasIdMarca(Integer marcasIdMarca) {
        this.marcasIdMarca = marcasIdMarca;
    }

    public Integer getUsuariosIdUsuario() {
        return usuariosIdUsuario;
    }

    public void setUsuariosIdUsuario(Integer usuariosIdUsuario) {
        this.usuariosIdUsuario = usuariosIdUsuario;
    }

}
