package ar.edu.refugio.web;

import jakarta.mvc.binding.BindingResult;
import jakarta.mvc.binding.ParamError;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Convierte los errores de validación de Jakarta MVC en un mapa
 * campo -> mensaje, cómodo de usar en las vistas: ${errores.nombre}.
 */
public final class Errores {

    private Errores() {
    }

    public static Map<String, String> desde(BindingResult resultado) {
        Map<String, String> errores = new LinkedHashMap<>();
        for (ParamError e : resultado.getAllErrors()) {
            // Si un campo tiene varios errores, mostramos el primero.
            errores.putIfAbsent(e.getParamName(), e.getMessage());
        }
        return errores;
    }

    /**
     * Convierte un texto en entero positivo. Devuelve null si está vacío o no es válido.
     * Se usa para parámetros opcionales de filtros e identificadores en la URL.
     */
    public static Integer aEntero(String texto) {
        if (texto == null || !texto.trim().matches("\\d{1,9}")) {
            return null;
        }
        return Integer.valueOf(texto.trim());
    }
}
