package ar.edu.refugio.model;

/**
 * Estados posibles de un animal del refugio.
 */
public enum EstadoAnimal {

    DISPONIBLE("Disponible"),
    EN_PROCESO("En proceso de adopción"),
    ADOPTADO("Adoptado");

    private final String descripcion;

    EstadoAnimal(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    /** Nombre de la constante, útil desde EL (${a.estado.codigo}). */
    public String getCodigo() {
        return name();
    }

    /** Convierte un texto en estado; devuelve null si el texto no es válido. */
    public static EstadoAnimal desdeTexto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        for (EstadoAnimal e : values()) {
            if (e.name().equals(texto.trim())) {
                return e;
            }
        }
        return null;
    }
}
