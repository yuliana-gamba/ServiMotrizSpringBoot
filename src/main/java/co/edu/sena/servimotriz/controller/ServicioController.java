package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.service.MediosPagosService;
import co.edu.sena.servimotriz.service.ServiciosRealizadosCabezasService;
import co.edu.sena.servimotriz.service.TiposDeServiciosService;
import co.edu.sena.servimotriz.service.VehiculosService;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Registro y consulta de servicios realizados (antes: ServicioServlet).
 * Lo pueden usar el Administrador y el Mecánico (el interceptor exige sesión).
 * - El Mecánico solo ve los servicios que él registró.
 * - El Administrador ve todos.
 * Registrar es siempre por POST. El mecánico responsable es el usuario en sesión
 * (no se elige en el formulario, para que nadie suplante a otro).
 */
@Controller
public class ServicioController {

    private final VehiculosService vehiculosService;
    private final TiposDeServiciosService tiposDeServiciosService;
    private final MediosPagosService mediosPagosService;
    private final ServiciosRealizadosCabezasService cabezasService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public ServicioController(VehiculosService vehiculosService, TiposDeServiciosService tiposDeServiciosService,
            MediosPagosService mediosPagosService, ServiciosRealizadosCabezasService cabezasService) {
        this.vehiculosService = vehiculosService;
        this.tiposDeServiciosService = tiposDeServiciosService;
        this.mediosPagosService = mediosPagosService;
        this.cabezasService = cabezasService;
    }

    @GetMapping("/ServicioServlet")
    public String listar(HttpServletRequest request, Model model) {
        return mostrar(request, model, null, null);
    }

    @PostMapping("/ServicioServlet")
    public String registrar(HttpServletRequest request, Model model) {

        Usuario usuario = (Usuario) request.getSession().getAttribute(Constantes.ATRIBUTO_SESION);

        try {
            LocalDate fecha = LocalDate.parse(request.getParameter("fecha")); // formato yyyy-MM-dd
            int vehiculoId = Integer.parseInt(request.getParameter("vehiculoId"));
            int medioPagoId = Integer.parseInt(request.getParameter("medioPagoId"));
            String descripcion = request.getParameter("descripcion");
            String referencia = request.getParameter("numeroRefPago");
            if (descripcion == null || descripcion.trim().isEmpty()) {
                descripcion = "Servicio realizado";
            }
            if (referencia == null || referencia.trim().isEmpty()) {
                referencia = "SIN-REF";
            }

            // Cada servicio marcado trae su cantidad en el campo "cantidad_<id>"
            List<int[]> items = new ArrayList<>();
            String[] marcados = request.getParameterValues("tipoServicio");
            if (marcados != null) {
                for (String m : marcados) {
                    int idTipo = Integer.parseInt(m);
                    int cantidad = 1;
                    String c = request.getParameter("cantidad_" + idTipo);
                    if (c != null && !c.trim().isEmpty()) {
                        cantidad = Integer.parseInt(c.trim());
                    }
                    if (cantidad < 1) {
                        cantidad = 1;
                    }
                    items.add(new int[]{idTipo, cantidad});
                }
            }
            if (items.isEmpty()) {
                return mostrar(request, model, null, "Selecciona al menos un servicio realizado.");
            }

            int id = cabezasService.registrarServicioCompleto(
                    fecha, descripcion.trim(), referencia.trim(), vehiculoId, medioPagoId,
                    usuario.getIdUsuario(), items);

            if (id > 0) {
                return mostrar(request, model, "Servicio registrado correctamente.", null);
            } else {
                return mostrar(request, model, null, "No se pudo registrar el servicio. Revisa los datos e inténtalo de nuevo.");
            }
        } catch (DateTimeParseException | NumberFormatException e) {
            return mostrar(request, model, null, "Datos del formulario inválidos.");
        }
    }

    private String mostrar(HttpServletRequest request, Model model, String ok, String error) {

        Usuario usuario = (Usuario) request.getSession().getAttribute(Constantes.ATRIBUTO_SESION);
        boolean esAdmin = usuario.getRolesIdRol() == Constantes.ROL_ADMIN;

        model.addAttribute("vehiculos", vehiculosService.listarVehiculos());
        model.addAttribute("tiposServicio", tiposDeServiciosService.listarTiposDeServicios());
        model.addAttribute("mediosPago", mediosPagosService.listarMediosPagos());
        model.addAttribute("servicios", cabezasService.generarReporte(
                null, null, null, null, esAdmin ? null : usuario.getIdUsuario()));
        model.addAttribute("hoy", LocalDate.now().toString()); // yyyy-MM-dd
        if (ok != null) {
            model.addAttribute("mensajeOk", ok);
        }
        if (error != null) {
            model.addAttribute("mensajeError", error);
        }
        return "servicios";
    }
}
