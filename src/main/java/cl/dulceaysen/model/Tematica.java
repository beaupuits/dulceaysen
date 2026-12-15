package cl.dulceaysen.model;

/** Temática de las galletas decoradas. */
public enum Tematica {
    CUMPLEANOS("Cumpleaños"),
    MATRIMONIO("Matrimonio"),
    BAUTIZO("Bautizo"),
    CORPORATIVO("Corporativo");

    private final String etiqueta;

    Tematica(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
