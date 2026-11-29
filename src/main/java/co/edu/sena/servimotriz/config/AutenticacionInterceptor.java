package co.edu.sena.servimotriz.config;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Autenticación y autorización en un solo lugar (en NetBeans era Filtro.SessionFilter).
 *
 * Regla de negocio: el Administrador (roles_id_rol = 1) puede acceder a todo. El Mecánico
 * (roles_id_rol = 2) solo puede acceder a /Mecanico/*, Vehículos y Servicios.
 * Las rutas que protege están registradas en WebConfig.
 */
public class AutenticacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler)
            throws IOException {

        String rutaSolicitada = req.getRequestURI().substring(req.getContextPath().length());

        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute(Constantes.ATRIBUTO_SESION) : null;

        // 1. Sin sesión iniciada: no puede entrar a ninguna ruta protegida.
        if (usuario == null) {
            resp.sendRedirect(req.getContextPath() + "/login?error=sesion");
            return false;
        }

        boolean esAdmin = usuario.getRolesIdRol() != null && usuario.getRolesIdRol() == Constantes.ROL_ADMIN;
        boolean esRutaSoloAdmin = rutaSolicitada.startsWith("/Admin/")
                || rutaSolicitada.equals("/admin_dashboardServlet")
                || rutaSolicitada.equals("/UsuariosServlet")
                || rutaSolicitada.equals("/reporteServiciosServlet")
                || rutaSolicitada.equals("/CatalogosServlet")
                || rutaSolicitada.equals("/exportarReporteServlet")
                || rutaSolicitada.equals("/RolesServlet");

        // 2. Ruta exclusiva de Admin, pero el usuario en sesión es Mecánico: no autorizado.
        if (esRutaSoloAdmin && !esAdmin) {
            resp.sendRedirect(req.getContextPath() + "/login?error=noAutorizado");
            return false;
        }

        // 3. Sesión válida y con el rol correcto: continúa la petición normalmente.
        return true;
    }
}
