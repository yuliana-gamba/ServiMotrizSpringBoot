package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.service.GenerosService;
import co.edu.sena.servimotriz.service.RolesService;
import co.edu.sena.servimotriz.service.TiposIdentificacionesService;
import co.edu.sena.servimotriz.service.UsuarioService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Gestión de usuarios (antes: UsuariosServlet): exclusiva del Administrador (el interceptor
 * ya bloquea esta ruta para cualquiera que no tenga rol Admin). Aquí es donde el Admin crea
 * las cuentas y les da acceso al sistema, y donde puede activar/inactivar cuentas existentes.
 *
 * Todas las operaciones que modifican datos usan POST. Listar (que no modifica nada) usa GET.
 */
@Controller
public class UsuariosController {

    private final UsuarioService usuarioService;
    private final RolesService rolesService;
    private final GenerosService generosService;
    private final TiposIdentificacionesService tiposIdentificacionesService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public UsuariosController(UsuarioService usuarioService, RolesService rolesService,
            GenerosService generosService, TiposIdentificacionesService tiposIdentificacionesService) {
        this.usuarioService = usuarioService;
        this.rolesService = rolesService;
        this.generosService = generosService;
        this.tiposIdentificacionesService = tiposIdentificacionesService;
    }

    @GetMapping("/UsuariosServlet")
    public String listar(Model model) {
        return mostrarListado(model, null);
    }

    @PostMapping("/UsuariosServlet")
    public String procesar(HttpServletRequest request, Model model) {

        String accion = request.getParameter("accion");

        if ("crear".equals(accion)) {
            return crearUsuario(request, model);
        } else if ("editar".equals(accion)) {
            return editarUsuario(request, model);
        } else if ("activar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("idUsuario"));
            usuarioService.activarUsuario(id);
            return mostrarListado(model, "Usuario activado correctamente.");
        } else if ("inactivar".equals(accion)) {
            int id = Integer.parseInt(request.getParameter("idUsuario"));
            usuarioService.inactivarUsuario(id);
            return mostrarListado(model, "Usuario inactivado correctamente.");
        } else {
            return mostrarListado(model, null);
        }
    }

    private String crearUsuario(HttpServletRequest request, Model model) {

        try {
            Usuario u = leerUsuarioDelFormulario(request, new Usuario());

            // La contraseña inicial la define el Admin al crear la cuenta.
            String claveInicial = request.getParameter("clave");
            if (claveInicial == null || claveInicial.length() < 6) {
                return mostrarListado(model,
                        "ERROR: la contraseña inicial debe tener al menos 6 caracteres.");
            }
            u.setClave(claveInicial);

            // La fecha de vencimiento de la clave se calcula automáticamente
            // (1 año desde la creación de la cuenta), no la digita el Admin.
            u.setFechaVencimientoClave(LocalDate.now().plusYears(1));

            boolean ok = usuarioService.insertarUsuario(u);
            return mostrarListado(model,
                    ok ? "Usuario creado correctamente." : "No se pudo crear el usuario. Verifica los datos (correo o identificación ya podrían estar registrados).");
        } catch (DateTimeParseException | NumberFormatException e) {
            return mostrarListado(model, "ERROR: datos del formulario inválidos (" + e.getMessage() + ").");
        }
    }

    private String editarUsuario(HttpServletRequest request, Model model) {

        try {
            int idUsuario = Integer.parseInt(request.getParameter("idUsuario"));
            Usuario existente = usuarioService.consultarUsuarioPorId(idUsuario);
            if (existente == null) {
                return mostrarListado(model, "ERROR: el usuario que intentas editar ya no existe.");
            }

            Usuario u = leerUsuarioDelFormulario(request, existente);
            u.setIdUsuario(idUsuario);
            // actualizarUsuario no toca la clave (eso es responsabilidad de
            // "Recuperar contraseña" o de un futuro reseteo por el Admin).

            boolean ok = usuarioService.actualizarUsuario(u);
            return mostrarListado(model,
                    ok ? "Usuario actualizado correctamente." : "No se pudo actualizar el usuario.");
        } catch (DateTimeParseException | NumberFormatException e) {
            return mostrarListado(model, "ERROR: datos del formulario inválidos (" + e.getMessage() + ").");
        }
    }

    /**
     * Lee los campos comunes a crear/editar desde el formulario y los
     * vuelca sobre el objeto Usuario recibido (nuevo o existente).
     */
    private Usuario leerUsuarioDelFormulario(HttpServletRequest request, Usuario u) {
        u.setNumeroIdentificacion(request.getParameter("numeroIdentificacion"));
        u.setNombre(request.getParameter("nombre"));
        u.setApellido(request.getParameter("apellido"));
        u.setFechaNacimiento(LocalDate.parse(request.getParameter("fechaNacimiento"))); // formato yyyy-MM-dd
        u.setTelefono(request.getParameter("telefono"));
        u.setCorreo(request.getParameter("correo"));
        u.setDireccion(request.getParameter("direccion"));
        u.setAutorizacionDatos("on".equals(request.getParameter("autorizacionDatos"))
                || "true".equals(request.getParameter("autorizacionDatos")));
        u.setGenerosIdGenero(Integer.parseInt(request.getParameter("generosIdGenero")));
        u.setTiposIdentificacionesIdTipoIdentificacion(
                Integer.parseInt(request.getParameter("tiposIdentificacionesIdTipoIdentificacion")));
        u.setRolesIdRol(Integer.parseInt(request.getParameter("rolesIdRol")));
        return u;
    }

    private String mostrarListado(Model model, String mensaje) {

        model.addAttribute("usuarios", usuarioService.listarUsuarios());
        model.addAttribute("roles", rolesService.listarRoles());
        model.addAttribute("generos", generosService.listarGeneros());
        model.addAttribute("tiposIdentificacion", tiposIdentificacionesService.listarTiposIdentificacion());
        if (mensaje != null) {
            model.addAttribute("mensaje", mensaje);
        }
        return "admin_usuarios";
    }
}
