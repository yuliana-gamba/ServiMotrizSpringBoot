package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

/**
 * Entidad de la tabla "tipos_de_servicios" (en NetBeans era la clase Modelo.TiposDeServicios).
 */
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

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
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
