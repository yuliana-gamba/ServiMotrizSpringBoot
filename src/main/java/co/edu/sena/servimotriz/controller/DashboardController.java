package co.edu.sena.servimotriz.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * Pantallas de inicio (antes: admin_dashboardServlet, Admin/admin_dashboard.jsp y
 * Mecanico/mecanico_dashboard.jsp). La validación de sesión y rol la hace AutenticacionInterceptor.
 */
@Controller
public class DashboardController {

    @GetMapping({"/admin_dashboardServlet", "/Admin/admin_dashboard"})
    public String adminDashboardGet() {
        return "admin_dashboard";
    }

    @PostMapping("/admin_dashboardServlet")
    public String adminDashboardPost() {
        return "admin_dashboard";
    }

    @GetMapping("/Mecanico/mecanico_dashboard")
    public String mecanicoDashboard() {
        return "mecanico_dashboard";
    }
}
