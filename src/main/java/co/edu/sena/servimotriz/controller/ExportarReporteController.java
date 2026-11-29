package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.dto.ReporteServicioFila;
import co.edu.sena.servimotriz.entity.TiposDeServicios;
import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.entity.Vehiculos;
import co.edu.sena.servimotriz.service.ServiciosRealizadosCabezasService;
import co.edu.sena.servimotriz.service.TiposDeServiciosService;
import co.edu.sena.servimotriz.service.UsuarioService;
import co.edu.sena.servimotriz.service.VehiculosService;
import co.edu.sena.servimotriz.util.ExportadorReporte;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Descarga el reporte de servicios en PDF o Excel (antes: exportarReporteServlet), con los
 * MISMOS filtros de la pantalla del reporte. Solo Administrador (lo exige el interceptor).
 * Va por POST, igual que la consulta del reporte.
 */
@Controller
public class ExportarReporteController {

    private final ServiciosRealizadosCabezasService cabezasService;
    private final TiposDeServiciosService tiposDeServiciosService;
    private final UsuarioService usuarioService;
    private final VehiculosService vehiculosService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public ExportarReporteController(ServiciosRealizadosCabezasService cabezasService,
            TiposDeServiciosService tiposDeServiciosService, UsuarioService usuarioService,
            VehiculosService vehiculosService) {
        this.cabezasService = cabezasService;
        this.tiposDeServiciosService = tiposDeServiciosService;
        this.usuarioService = usuarioService;
        this.vehiculosService = vehiculosService;
    }

    @GetMapping("/exportarReporteServlet")
    public String volverAlReporte() {
        return "redirect:/reporteServiciosServlet";
    }

    /** No devuelve una vista: escribe el archivo (PDF o Excel) directamente en la respuesta. */
    @PostMapping("/exportarReporteServlet")
    public void exportar(HttpServletRequest request, HttpServletResponse response) throws IOException {

        LocalDate fechaInicio = fecha(request.getParameter("fechaInicio"));
        LocalDate fechaFin = fecha(request.getParameter("fechaFin"));
        Integer vehiculoId = entero(request.getParameter("vehiculoId"));
        Integer tipoServicioId = entero(request.getParameter("tipoServicioId"));
        Integer mecanicoId = entero(request.getParameter("mecanicoId"));

        List<ReporteServicioFila> filas = cabezasService
                .generarReporte(fechaInicio, fechaFin, vehiculoId, tipoServicioId, mecanicoId);

        double total = 0;
        for (ReporteServicioFila f : filas) {
            total += f.getTotal();
        }

        // Descripción legible de los filtros, para que quede escrita en el archivo
        List<String> partes = new ArrayList<>();
        DateTimeFormatter bonito = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        if (fechaInicio != null) {
            partes.add("desde " + bonito.format(fechaInicio));
        }
        if (fechaFin != null) {
            partes.add("hasta " + bonito.format(fechaFin));
        }
        if (vehiculoId != null) {
            for (Vehiculos v : vehiculosService.listarVehiculos()) {
                if (v.getIdVehiculo().equals(vehiculoId)) {
                    partes.add("vehículo " + v.getPlaca());
                }
            }
        }
        if (tipoServicioId != null) {
            for (TiposDeServicios t : tiposDeServiciosService.listarTiposDeServicios()) {
                if (t.getIdTipoDeServicio().equals(tipoServicioId)) {
                    partes.add("servicio " + t.getNombreServicioHacer());
                }
            }
        }
        if (mecanicoId != null) {
            for (Usuario u : usuarioService.listarUsuarios()) {
                if (u.getIdUsuario().equals(mecanicoId)) {
                    partes.add("mecánico " + u.getNombre() + " " + u.getApellido());
                }
            }
        }
        String filtros = partes.isEmpty() ? "ninguno (todos los servicios)" : String.join(", ", partes);

        String stamp = new SimpleDateFormat("yyyyMMdd_HHmm").format(new Date());
        byte[] contenido;
        if ("xlsx".equals(request.getParameter("formato"))) {
            contenido = ExportadorReporte.generarXlsx(filas, filtros, total);
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setHeader("Content-Disposition", "attachment; filename=\"reporte_servicios_" + stamp + ".xlsx\"");
        } else {
            contenido = ExportadorReporte.generarPdf(filas, filtros, total);
            response.setContentType("application/pdf");
            response.setHeader("Content-Disposition", "attachment; filename=\"reporte_servicios_" + stamp + ".pdf\"");
        }
        response.setContentLength(contenido.length);
        response.getOutputStream().write(contenido);
        response.getOutputStream().flush();
    }

    private LocalDate fecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valor); // formato yyyy-MM-dd
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private Integer entero(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
