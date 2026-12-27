package ar.edu.refugio.model;

/**
 * Estados posibles de una solicitud de adopción.
 */
public enum EstadoSolicitud {

    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada");

    private final String descripcion;

    EstadoSolicitud(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCodigo() {
        return name();
    }

    /** Convierte un texto en estado; devuelve null si el texto no es válido. */
    public static EstadoSolicitud desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        for (EstadoSolicitud e : values()) {
            if (e.name().equals(texto.trim())) {
                return e;
            }
        }
        return null;
    }
}
