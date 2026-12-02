package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;


@Entity
@Table(name = "tipos_de_servicios")
public class TiposDeServicios {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_tipo_de_servicio")
    private Integer idTipoDeServicio;

    @Column(name = "nombre_servicio_hacer")
    private String nombreServicioHacer;

    @Column(name = "valor")
    private Double valor;


    public TiposDeServicios() {
    }

    public Integer getIdTipoDeServicio() {
        return idTipoDeServicio;
    }

    public void setIdTipoDeServicio(Integer idTipoDeServicio) {
        this.idTipoDeServicio = idTipoDeServicio;
    }

    public String getNombreServicioHacer() {
        return nombreServicioHacer;
    }

    public void setNombreServicioHacer(String nombreServicioHacer) {
        this.nombreServicioHacer = nombreServicioHacer;
    }

    public Double getValor() {
        return valor;
    }

    public void setValor(Double valor) {
        this.valor = valor;
    }

}
