package cl.dulceaysen.model;

/** Cobertura de los cupcakes. */
public enum Cobertura {
    BUTTERCREAM("Buttercream"),
    GANACHE("Ganache"),
    FONDANT("Fondant");

    private final String etiqueta;

    Cobertura(String etiqueta) {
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
