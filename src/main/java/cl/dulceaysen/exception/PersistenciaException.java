package cl.dulceaysen.exception;

/**
 * Envuelve los errores técnicos de la capa de persistencia (SQLException, datos
 * corruptos en la base, etc.) para que las capas superiores no dependan de JDBC.
 */
public class PersistenciaException extends Exception {

    private static final long serialVersionUID = 1L;

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }

    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
