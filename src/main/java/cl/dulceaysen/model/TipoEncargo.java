package cl.dulceaysen.model;

/** Tipos de encargo que ofrece la pastelería y el prefijo de su código (regla C5). */
public enum TipoEncargo {
    TORTA("TOR", "Torta"),
    CUPCAKES("CUP", "Cupcakes"),
    GALLETAS("GAL", "Galletas decoradas");

    private final String prefijo;
    private final String etiqueta;

    TipoEncargo(String prefijo, String etiqueta) {
        this.prefijo = prefijo;
        this.etiqueta = etiqueta;
    }

    public String getPrefijo() {
        return prefijo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
