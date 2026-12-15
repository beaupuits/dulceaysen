package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;

/**
 * Estados por los que pasa un encargo (regla C6). El orden de declaración es el
 * orden del flujo: un encargo solo puede avanzar al estado siguiente.
 */
public enum EstadoEncargo {
    SOLICITADO("Solicitado"),
    EN_ELABORACION("En elaboración"),
    DECORADO("Decorado"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    EstadoEncargo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    /** @return true si el encargo ya no puede avanzar más. */
    public boolean esFinal() {
        return this == ENTREGADO;
    }

    /**
     * Devuelve el estado que sigue en el flujo.
     *
     * @throws ValidacionException si el estado actual es el último (Entregado)
     */
    public EstadoEncargo siguiente() throws ValidacionException {
        if (esFinal()) {
            throw new ValidacionException("El encargo ya fue entregado: no hay un estado siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
