package ar.edu.refugio.config;

import jakarta.mvc.security.Csrf;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.HashMap;
import java.util.Map;

/**
 * Punto de entrada de Jakarta MVC. Todos los controladores quedan bajo /app.
 */
@ApplicationPath("app")
public class MvcApplication extends Application {

    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> props = new HashMap<>();
        // Protección CSRF IMPLÍCITA: todo POST debe incluir el token CSRF,
        // de lo contrario Krazo rechaza el pedido con 403.
        props.put(Csrf.CSRF_PROTECTION, Csrf.CsrfOptions.IMPLICIT);
        return props;
    }
}
