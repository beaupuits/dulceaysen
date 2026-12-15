package cl.dulceaysen.model;

/** Tamaño de las galletas decoradas. */
public enum TamanoGalleta {
    PEQUENA("Pequeña"),
    MEDIANA("Mediana"),
    GRANDE("Grande");

    private final String etiqueta;

    TamanoGalleta(String etiqueta) {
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
