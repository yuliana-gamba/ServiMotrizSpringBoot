package co.edu.sena.servimotriz.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Registra el interceptor de sesión en las mismas rutas que protegía el @WebFilter de NetBeans.
 */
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
