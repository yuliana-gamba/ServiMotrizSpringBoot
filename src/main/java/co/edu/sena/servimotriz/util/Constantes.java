package co.edu.sena.servimotriz.util;

/**
 * Valores fijos que usa el sistema (en NetBeans estaban repetidos dentro de los Servlets y del Filtro).
 */
public final class Constantes {

    private Constantes() {
    }

    /** Nombre con el que se guarda el usuario en la sesión (session.setAttribute("usuario", ...)). */
    public static final String ATRIBUTO_SESION = "usuario";

    /** roles_id_rol del Administrador. */
    public static final int ROL_ADMIN = 1;

    /** roles_id_rol del Mecánico. */
    public static final int ROL_MECANICO = 2;
}
