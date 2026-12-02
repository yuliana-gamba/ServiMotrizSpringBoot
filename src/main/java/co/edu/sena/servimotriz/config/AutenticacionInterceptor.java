package co.edu.sena.servimotriz.config;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;


public class AutenticacionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler)
            throws IOException {

        String rutaSolicitada = req.getRequestURI().substring(req.getContextPath().length());

        HttpSession session = req.getSession(false);
        Usuario usuario = (session != null) ? (Usuario) session.getAttribute(Constantes.ATRIBUTO_SESION) : null;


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


        if (esRutaSoloAdmin && !esAdmin) {
            resp.sendRedirect(req.getContextPath() + "/login?error=noAutorizado");
            return false;
        }


        return true;
    }
}
