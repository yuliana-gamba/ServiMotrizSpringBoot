package co.edu.sena.servimotriz.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.IdClass;
import java.io.Serializable;
import java.util.Objects;

/**
 * Entidad de la tabla "roles_has_permisos" (en NetBeans era la clase Modelo.RolesHasPermisos).
 */
@Entity
@Table(name = "roles_has_permisos")
@IdClass(RolesHasPermisos.Llave.class)
public class RolesHasPermisos {

    @Id
    @Column(name = "roles_id_rol")
    private Integer rolesIdRol;

    @Id
    @Column(name = "permisos_id_permiso")
    private Integer permisosIdPermiso;

    /** Constructor vacío: lo necesita JPA para crear los objetos al leer de la base de datos. */
    public RolesHasPermisos() {
    }

    public Integer getRolesIdRol() {
        return rolesIdRol;
    }

    public void setRolesIdRol(Integer rolesIdRol) {
        this.rolesIdRol = rolesIdRol;
    }

    public Integer getPermisosIdPermiso() {
        return permisosIdPermiso;
    }

    public void setPermisosIdPermiso(Integer permisosIdPermiso) {
        this.permisosIdPermiso = permisosIdPermiso;
    }

    /** Llave compuesta de la tabla (roles_id_rol + permisos_id_permiso). */
    public static class Llave implements Serializable {

        private Integer rolesIdRol;
        private Integer permisosIdPermiso;

        public Llave() {
        }

        public Llave(Integer rolesIdRol, Integer permisosIdPermiso) {
            this.rolesIdRol = rolesIdRol;
            this.permisosIdPermiso = permisosIdPermiso;
        }

        public Integer getRolesIdRol() {
            return rolesIdRol;
        }

        public Integer getPermisosIdPermiso() {
            return permisosIdPermiso;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) {
                return true;
            }
            if (!(o instanceof Llave)) {
                return false;
            }
            Llave otra = (Llave) o;
            return Objects.equals(rolesIdRol, otra.rolesIdRol) && Objects.equals(permisosIdPermiso, otra.permisosIdPermiso);
        }

        @Override
        public int hashCode() {
            return Objects.hash(rolesIdRol, permisosIdPermiso);
        }
    }

}
