package cl.dulceaysen.exception;

/**
 * Se lanza cuando un dato ingresado o una regla de negocio no se cumple
 * (rango fuera de límites, formato inválido, transición de estado no permitida, etc.).
 * El mensaje siempre está redactado para ser mostrado directamente al usuario.
 */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
