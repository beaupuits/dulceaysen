package cl.dulceaysen.model;

/** Sabores disponibles para todos los tipos de encargo. */
public enum Sabor {
    VAINILLA("Vainilla"),
    CHOCOLATE("Chocolate"),
    LUCUMA("Lúcuma"),
    LIMON("Limón"),
    FRAMBUESA("Frambuesa");

    private final String etiqueta;

    Sabor(String etiqueta) {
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
