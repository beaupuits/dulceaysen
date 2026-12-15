package cl.dulceaysen.model;

/**
 * Contrato de los encargos que llevan un detalle único elegido por el cliente
 * (regla C3). Cupcakes no la implementa porque no lleva personalización individual.
 */
public interface Personalizable {

    /** @return el texto que la pastelería usa para decorar el pedido. */
    String getDetallePersonalizacion();
}
