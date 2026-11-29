package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import java.time.LocalDate;

/**
 * Entidad de la tabla "usuarios" (en NetBeans era la clase Modelo.Usuario).
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;

    @Column(name = "numero_identificacion")
    private String numeroIdentificacion;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "apellido")
    private String apellido;

    @Column(name = "fecha_nacimiento")
    private LocalDate fechaNacimiento;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "correo")
    private String correo;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "clave")
    private String clave;

    @Column(name = "fecha_vencimiento_clave")
    private LocalDate fechaVencimientoClave;

    @Column(name = "autorizacion_datos")
    private Boolean autorizacionDatos;

    @Column(name = "generos_id_genero")
    private Integer generosIdGenero;

    @Column(name = "tipos_identificaciones_id_tipo_identificacion")
    private Integer tiposIdentificacionesIdTipoIdentificacion;

    @Column(name = "roles_id_rol")
    private Integer rolesIdRol;

    // insertable = false: igual que el INSERT de tu UsuarioDAO, que no enviaba "estado"
    // y dejaba que MySQL pusiera el valor por defecto.
    @Column(name = "estado", insertable = false)
    private Boolean estado;

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
    public Usuario() {
    }

    public Integer getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Integer idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getNumeroIdentificacion() {
        return numeroIdentificacion;
    }

    public void setNumeroIdentificacion(String numeroIdentificacion) {
        this.numeroIdentificacion = numeroIdentificacion;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getClave() {
        return clave;
    }

    public void setClave(String clave) {
        this.clave = clave;
    }

    public LocalDate getFechaVencimientoClave() {
        return fechaVencimientoClave;
    }

    public void setFechaVencimientoClave(LocalDate fechaVencimientoClave) {
        this.fechaVencimientoClave = fechaVencimientoClave;
    }

    public Boolean getAutorizacionDatos() {
        return autorizacionDatos;
    }

    public void setAutorizacionDatos(Boolean autorizacionDatos) {
        this.autorizacionDatos = autorizacionDatos;
    }

    public Integer getGenerosIdGenero() {
        return generosIdGenero;
    }

    public void setGenerosIdGenero(Integer generosIdGenero) {
        this.generosIdGenero = generosIdGenero;
    }

    public Integer getTiposIdentificacionesIdTipoIdentificacion() {
        return tiposIdentificacionesIdTipoIdentificacion;
    }

    public void setTiposIdentificacionesIdTipoIdentificacion(Integer tiposIdentificacionesIdTipoIdentificacion) {
        this.tiposIdentificacionesIdTipoIdentificacion = tiposIdentificacionesIdTipoIdentificacion;
    }

    public Integer getRolesIdRol() {
        return rolesIdRol;
    }

    public void setRolesIdRol(Integer rolesIdRol) {
        this.rolesIdRol = rolesIdRol;
    }

    public Boolean getEstado() {
        return estado;
    }

    public void setEstado(Boolean estado) {
        this.estado = estado;
    }

}
