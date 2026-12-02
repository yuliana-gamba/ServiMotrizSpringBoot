package co.edu.sena.servimotriz.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new AutenticacionInterceptor())
                .addPathPatterns(
                        "/Admin/**",
                        "/Mecanico/**",
                        "/admin_dashboardServlet",
                        "/UsuariosServlet",
                        "/reporteServiciosServlet",
                        "/ServicioServlet",
                        "/VehiculosServlet",
                        "/CatalogosServlet",
                        "/exportarReporteServlet",
                        "/RolesServlet");
    }
}
