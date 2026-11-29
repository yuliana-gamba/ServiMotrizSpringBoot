package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.entity.Usuario;
import co.edu.sena.servimotriz.entity.Vehiculos;
import co.edu.sena.servimotriz.service.MarcasService;
import co.edu.sena.servimotriz.service.VehiculosService;
import co.edu.sena.servimotriz.util.Constantes;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;

/**
 * Gestión de vehículos (antes: VehiculosServlet).
 * - Administrador y Mecánico: ver, registrar y editar.
 * - Solo el Administrador: eliminar (y solo si el vehículo no tiene servicios).
 * Todo lo que modifica datos va por POST.
 */
@Controller
public class VehiculosController {

    private final VehiculosService vehiculosService;
    private final MarcasService marcasService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public VehiculosController(VehiculosService vehiculosService, MarcasService marcasService) {
        this.vehiculosService = vehiculosService;
        this.marcasService = marcasService;
    }

    @GetMapping("/VehiculosServlet")
    public String listar(Model model) {
        return mostrar(model, null, null);
    }

    @PostMapping("/VehiculosServlet")
    public String procesar(HttpServletRequest request, Model model) {

        Usuario usuario = (Usuario) request.getSession().getAttribute(Constantes.ATRIBUTO_SESION);
        String accion = request.getParameter("accion");

        try {
            if ("crear".equals(accion) || "editar".equals(accion)) {
                String placa = request.getParameter("placa");
                String color = request.getParameter("color");
                String modelo = request.getParameter("modelo");
                int marcaId = Integer.parseInt(request.getParameter("marcaId"));

                if (placa == null || placa.trim().isEmpty() || color == null || color.trim().isEmpty()
                        || modelo == null || modelo.trim().isEmpty()) {
                    return mostrar(model, null, "Placa, color y modelo son obligatorios.");
                }
                placa = placa.trim().toUpperCase();

                Vehiculos v = new Vehiculos();
                v.setPlaca(placa);
                v.setColor(color.trim());
                v.setModelo(modelo.trim());
                v.setMarcasIdMarca(marcaId);

                if ("crear".equals(accion)) {
                    if (vehiculosService.existePlaca(placa, 0)) {
                        return mostrar(model, null, "Ya existe un vehículo con la placa " + placa + ".");
                    }
                    v.setFechaRegVehi(LocalDate.now());
                    v.setUsuariosIdUsuario(usuario.getIdUsuario()); // quien lo registra
                    boolean ok = vehiculosService.insertarVehiculo(v);
                    return mostrar(model, ok ? "Vehículo registrado correctamente." : null,
                            ok ? null : "No se pudo registrar el vehículo.");
                } else {
                    int id = Integer.parseInt(request.getParameter("idVehiculo"));
                    Vehiculos existente = vehiculosService.consultarVehiculo(id);
                    if (existente == null) {
                        return mostrar(model, null, "El vehículo que intentas editar ya no existe.");
                    }
                    if (vehiculosService.existePlaca(placa, id)) {
                        return mostrar(model, null, "Ya existe otro vehículo con la placa " + placa + ".");
                    }
                    v.setIdVehiculo(id);
                    v.setFechaRegVehi(existente.getFechaRegVehi());          // se conserva
                    v.setUsuariosIdUsuario(existente.getUsuariosIdUsuario()); // se conserva
                    boolean ok = vehiculosService.actualizarVehiculo(v);
                    return mostrar(model, ok ? "Vehículo actualizado correctamente." : null,
                            ok ? null : "No se pudo actualizar el vehículo.");
                }

            } else if ("eliminar".equals(accion)) {
                if (usuario.getRolesIdRol() != Constantes.ROL_ADMIN) {
                    return mostrar(model, null, "Solo el administrador puede eliminar vehículos.");
                }
                int id = Integer.parseInt(request.getParameter("idVehiculo"));
                boolean ok = vehiculosService.eliminarVehiculo(id);
                return mostrar(model, ok ? "Vehículo eliminado." : null,
                        ok ? null : "No se pudo eliminar: el vehículo tiene servicios registrados.");
            } else {
                return mostrar(model, null, null);
            }
        } catch (NumberFormatException e) {
            return mostrar(model, null, "Datos del formulario inválidos.");
        }
    }

    private String mostrar(Model model, String ok, String error) {
        model.addAttribute("vehiculos", vehiculosService.listarVehiculosConMarca());
        model.addAttribute("marcas", marcasService.listarMarcas());
        if (ok != null) {
            model.addAttribute("mensajeOk", ok);
        }
        if (error != null) {
            model.addAttribute("mensajeError", error);
        }
        return "vehiculos";
    }
}
