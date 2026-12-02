package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.service.UsuarioService;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;


@Controller
public class LoginController {

    private final UsuarioService usuarioService;


    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }


    @GetMapping("/")
    public String inicio() {
        return "redirect:/login";
    }


    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }


    @GetMapping("/loginServlet")
    public String loginGet(HttpServletRequest request) {
        return procesarLogin(request);
    }

    @PostMapping("/loginServlet")
    public String loginPost(HttpServletRequest request) {
        return procesarLogin(request);
    }

    private String procesarLogin(HttpServletRequest request) {
        String correo = request.getParameter("correo");
        if (correo != null) {
            correo = correo.trim();
        }
        String password = request.getParameter("password");

        boolean esValido = usuarioService.validarUsuario(correo, password);

        Usuario usuario = esValido ? usuarioService.consultarUsuario(correo) : null;

        if (esValido && usuario != null) {

            HttpSession session = request.getSession();
            session.setAttribute(Constantes.ATRIBUTO_SESION, usuario);

            if (usuario.getRolesIdRol() == Constantes.ROL_ADMIN) {
                return "redirect:/admin_dashboardServlet";
            } else {
                return "redirect:/Mecanico/mecanico_dashboard";
            }
        } else {
            // Distinguir "cuenta inactiva" de "datos incorrectos" para que el mensaje sea claro.
            Usuario existente = (correo != null) ? usuarioService.consultarUsuario(correo) : null;
            boolean claveCorrecta = existente != null && password != null && password.equals(existente.getClave());
            if (existente != null && !Boolean.TRUE.equals(existente.getEstado()) && claveCorrecta) {
                return "redirect:/login?error=inactivo";
            } else {
                return "redirect:/login?error=true";
            }
        }
    }


    @GetMapping("/logoutServlet")
    public String logoutGet(HttpServletRequest request) {
        return cerrarSesion(request);
    }

    @PostMapping("/logoutServlet")
    public String logoutPost(HttpServletRequest request) {
        return cerrarSesion(request);
    }

    private String cerrarSesion(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }
}
