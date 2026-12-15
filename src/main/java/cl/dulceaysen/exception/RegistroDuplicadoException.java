package cl.dulceaysen.exception;

/**
 * Se lanza al intentar registrar un código de encargo o un RUT que ya existe.
 */
public class RegistroDuplicadoException extends ValidacionException {

    private static final long serialVersionUID = 1L;

    public RegistroDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
