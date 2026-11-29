package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.service.RolesService;
import co.edu.sena.servimotriz.service.UsuarioService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Consulta de roles y permisos (antes: RolesServlet). Solo lectura y solo Administrador.
 * Muestra los roles que existen en la base de datos y cuántos usuarios tiene cada uno.
 */
@Controller
public class RolesController {

    private final RolesService rolesService;
    private final UsuarioService usuarioService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public RolesController(RolesService rolesService, UsuarioService usuarioService) {
        this.rolesService = rolesService;
        this.usuarioService = usuarioService;
    }

    @GetMapping("/RolesServlet")
    public String mostrarRoles(Model model) {

        Map<Integer, Integer> usuariosPorRol = new LinkedHashMap<>();
        for (Usuario u : usuarioService.listarUsuarios()) {
            usuariosPorRol.merge(u.getRolesIdRol(), 1, Integer::sum);
        }

        model.addAttribute("roles", rolesService.listarRoles());
        model.addAttribute("usuariosPorRol", usuariosPorRol);
        return "roles";
    }
}
