package co.edu.sena.servimotriz.controller;

import co.edu.sena.servimotriz.dto.ItemCatalogo;
import co.edu.sena.servimotriz.entity.Marcas;
import co.edu.sena.servimotriz.entity.MediosPagos;
import co.edu.sena.servimotriz.entity.TiposDeServicios;
import co.edu.sena.servimotriz.service.MarcasService;
import co.edu.sena.servimotriz.service.MediosPagosService;
import co.edu.sena.servimotriz.service.TiposDeServiciosService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.ArrayList;
import java.util.List;

/**
 * Catálogos del sistema (antes: CatalogosServlet), solo Administrador (lo exige el interceptor):
 *   tipo=servicios -> Tipos de servicio (nombre + precio)
 *   tipo=marcas    -> Marcas
 *   tipo=pagos     -> Medios de pago
 * Consultar es por GET; crear, editar y eliminar son por POST.
 * Cambiar el precio de un tipo de servicio NO modifica servicios ya registrados
 * (cada servicio guarda su propio subtotal).
 */
@Controller
public class CatalogosController {

    private final TiposDeServiciosService tiposDeServiciosService;
    private final MarcasService marcasService;
    private final MediosPagosService mediosPagosService;

    // Inyección por constructor: Spring entrega aquí los servicios ya creados.
    public CatalogosController(TiposDeServiciosService tiposDeServiciosService, MarcasService marcasService,
            MediosPagosService mediosPagosService) {
        this.tiposDeServiciosService = tiposDeServiciosService;
        this.marcasService = marcasService;
        this.mediosPagosService = mediosPagosService;
    }

    @GetMapping("/CatalogosServlet")
    public String listar(HttpServletRequest request, Model model) {
        return mostrar(model, tipoValido(request.getParameter("tipo")), null, null);
    }

    @PostMapping("/CatalogosServlet")
    public String procesar(HttpServletRequest request, Model model) {

        String tipo = tipoValido(request.getParameter("tipo"));
        String accion = request.getParameter("accion");
        String nombre = request.getParameter("nombre");
        if (nombre != null) {
            nombre = nombre.trim();
        }

        try {
            if ("crear".equals(accion) || "editar".equals(accion)) {
                if (nombre == null || nombre.isEmpty()) {
                    return mostrar(model, tipo, null, "El nombre es obligatorio.");
                }
                boolean esEditar = "editar".equals(accion);
                int id = esEditar ? Integer.parseInt(request.getParameter("id")) : 0;
                boolean ok;

                if ("servicios".equals(tipo)) {
                    double valor = Double.parseDouble(request.getParameter("valor").trim().replace(",", "."));
                    if (valor < 0) {
                        return mostrar(model, tipo, null, "El precio no puede ser negativo.");
                    }
                    TiposDeServicios t = new TiposDeServicios();
                    t.setIdTipoDeServicio(id);
                    t.setNombreServicioHacer(nombre);
                    t.setValor(valor);
                    ok = esEditar ? tiposDeServiciosService.actualizarTipoDeServicio(t)
                            : tiposDeServiciosService.insertarTipoDeServicio(t);
                } else if ("marcas".equals(tipo)) {
                    Marcas m = new Marcas();
                    m.setIdMarca(id);
                    m.setDescripcionMarca(nombre);
                    ok = esEditar ? marcasService.actualizarMarca(m) : marcasService.insertarMarca(m);
                } else {
                    MediosPagos p = new MediosPagos();
                    p.setIdMedioPago(id);
                    p.setDescripcionMedioPago(nombre);
                    ok = esEditar ? mediosPagosService.actualizarMedioPago(p) : mediosPagosService.insertarMedioPago(p);
                }
                return mostrar(model, tipo, ok ? (esEditar ? "Registro actualizado." : "Registro creado.") : null,
                        ok ? null : "No se pudo guardar el registro.");

            } else if ("eliminar".equals(accion)) {
                int id = Integer.parseInt(request.getParameter("id"));
                boolean ok;
                if ("servicios".equals(tipo)) {
                    ok = tiposDeServiciosService.eliminarTipoDeServicio(id);
                } else if ("marcas".equals(tipo)) {
                    ok = marcasService.eliminarMarca(id);
                } else {
                    ok = mediosPagosService.eliminarMedioPago(id);
                }
                return mostrar(model, tipo, ok ? "Registro eliminado." : null,
                        ok ? null : "No se pudo eliminar: está en uso (hay vehículos o servicios que lo usan).");
            } else {
                return mostrar(model, tipo, null, null);
            }
        } catch (NumberFormatException | NullPointerException e) {
            return mostrar(model, tipo, null, "Datos del formulario inválidos.");
        }
    }

    private String tipoValido(String tipo) {
        if ("marcas".equals(tipo) || "pagos".equals(tipo)) {
            return tipo;
        }
        return "servicios";
    }

    private String mostrar(Model model, String tipo, String ok, String error) {

        List<ItemCatalogo> items = new ArrayList<>();
        String titulo;
        if ("servicios".equals(tipo)) {
            titulo = "Tipos de servicio";
            for (TiposDeServicios t : tiposDeServiciosService.listarTiposDeServicios()) {
                items.add(new ItemCatalogo(t.getIdTipoDeServicio(), t.getNombreServicioHacer(),
                        t.getValor() == null ? 0 : t.getValor()));
            }
        } else if ("marcas".equals(tipo)) {
            titulo = "Marcas";
            for (Marcas m : marcasService.listarMarcas()) {
                items.add(new ItemCatalogo(m.getIdMarca(), m.getDescripcionMarca(), 0));
            }
        } else {
            titulo = "Medios de pago";
            for (MediosPagos p : mediosPagosService.listarMediosPagos()) {
                items.add(new ItemCatalogo(p.getIdMedioPago(), p.getDescripcionMedioPago(), 0));
            }
        }

        model.addAttribute("tipo", tipo);
        model.addAttribute("titulo", titulo);
        model.addAttribute("items", items);
        if (ok != null) {
            model.addAttribute("mensajeOk", ok);
        }
        if (error != null) {
            model.addAttribute("mensajeError", error);
        }
        return "catalogos";
    }
}
