package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.dto.ReporteServicioFila;
import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.service.ServiciosRealizadosCabezasService;
import co.edu.sena.servimotriz.service.TiposDeServiciosService;
import co.edu.sena.servimotriz.service.UsuarioService;
import co.edu.sena.servimotriz.service.VehiculosService;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.ServletException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consulta y reporte de servicios realizados (antes: reporteServiciosServlet).
 * Exclusivo del Administrador (protegido por el interceptor). Permite filtrar por rango
 * de fechas, vehículo, tipo de servicio y mecánico responsable, y muestra el total de
 * ingresos de los resultados filtrados.
 *
 * La consulta (que no modifica datos) se solicita por POST, como pediste para todas
 * las operaciones del sistema.
 */
@Controller
public class ReporteServiciosController {

    private final ServiciosRealizadosCabezasService cabezasService;
    private final TiposDeServiciosService tiposDeServiciosService;
    private final UsuarioService usuarioService;
    private final VehiculosService vehiculosService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public ReporteServiciosController(ServiciosRealizadosCabezasService cabezasService,
            TiposDeServiciosService tiposDeServiciosService, UsuarioService usuarioService,
            VehiculosService vehiculosService) {
        this.cabezasService = cabezasService;
        this.tiposDeServiciosService = tiposDeServiciosService;
        this.usuarioService = usuarioService;
        this.vehiculosService = vehiculosService;
    }

    @GetMapping("/reporteServiciosServlet")
    public String mostrarFiltros(Model model) {
        // Primera entrada a la pantalla: se muestran los filtros vacíos,
        // sin resultados todavía.
        cargarListasParaFiltros(model);
        return "admin_reporte_servicios";
    }

    @PostMapping("/reporteServiciosServlet")
    public String consultar(HttpServletRequest request, Model model) throws ServletException {

        LocalDate fechaInicio = parsearFechaOpcional(request.getParameter("fechaInicio"));
        LocalDate fechaFin = parsearFechaOpcional(request.getParameter("fechaFin"));
        Integer vehiculoId = parsearEnteroOpcional(request.getParameter("vehiculoId"));
        Integer tipoServicioId = parsearEnteroOpcional(request.getParameter("tipoServicioId"));
        Integer mecanicoId = parsearEnteroOpcional(request.getParameter("mecanicoId"));

        List<ReporteServicioFila> resultados = cabezasService.generarReporte(
                fechaInicio, fechaFin, vehiculoId, tipoServicioId, mecanicoId);

        double totalIngresos = 0;
        for (ReporteServicioFila fila : resultados) {
            totalIngresos += fila.getTotal();
        }

        model.addAttribute("resultados", resultados);
        model.addAttribute("totalIngresos", totalIngresos);
        model.addAttribute("cantidadServicios", resultados.size());

        // Se devuelven los filtros que el usuario escogió, para dejarlos
        // marcados en el formulario después de consultar.
        model.addAttribute("filtroFechaInicio", request.getParameter("fechaInicio"));
        model.addAttribute("filtroFechaFin", request.getParameter("fechaFin"));
        model.addAttribute("filtroVehiculoId", vehiculoId);
        model.addAttribute("filtroTipoServicioId", tipoServicioId);
        model.addAttribute("filtroMecanicoId", mecanicoId);

        cargarListasParaFiltros(model);
        return "admin_reporte_servicios";
    }

    private void cargarListasParaFiltros(Model model) {
        model.addAttribute("vehiculos", vehiculosService.listarVehiculos());
        model.addAttribute("tiposServicio", tiposDeServiciosService.listarTiposDeServicios());

        List<Usuario> mecanicos = new ArrayList<>();
        for (Usuario u : usuarioService.listarUsuarios()) {
            if (u.getRolesIdRol() == Constantes.ROL_MECANICO) { // 2 = Mecánico
                mecanicos.add(u);
            }
        }
        model.addAttribute("mecanicos", mecanicos);
    }

    private LocalDate parsearFechaOpcional(String valor) throws ServletException {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor); // formato yyyy-MM-dd
        } catch (DateTimeParseException e) {
            throw new ServletException("Fecha inválida en el filtro del reporte: " + valor, e);
        }
    }

    private Integer parsearEnteroOpcional(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.parseInt(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
