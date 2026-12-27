package ar.edu.refugio.exception;

/**
 * Error técnico al acceder a la base de datos (envuelve a SQLException).
 * El mensaje es apto para mostrar al usuario; el detalle técnico queda en la causa.
 */
public class DatosException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public DatosException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
