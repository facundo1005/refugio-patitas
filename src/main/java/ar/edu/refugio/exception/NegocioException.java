package ar.edu.refugio.exception;

/**
 * Se lanza cuando una operación viola una regla de negocio del refugio
 * (por ejemplo, pedir la adopción de un animal que ya fue adoptado).
 */
public class NegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
