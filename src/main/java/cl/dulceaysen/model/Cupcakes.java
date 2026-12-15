package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.Validaciones;

/** Caja de cupcakes: se cobra por unidad, con recargo si la cobertura es fondant. No es personalizable. */
public class Cupcakes extends Encargo {

    public static final int PRECIO_UNIDAD = 1_800;
    public static final int RECARGO_FONDANT = 500;

    private int cantidad;
    private Cobertura cobertura;

    public Cupcakes(String codigo, Sabor sabor, int diasAnticipacion, EstadoEncargo estado, Cliente cliente,
                    int cantidad, Cobertura cobertura) throws ValidacionException {
        super(codigo, TipoEncargo.CUPCAKES, sabor, diasAnticipacion, estado, cliente);
        setCantidad(cantidad);
        setCobertura(cobertura);
    }

    /** Sobrecarga para encargos nuevos (quedan en estado Solicitado). */
    public Cupcakes(String codigo, Sabor sabor, int diasAnticipacion, Cliente cliente,
                    int cantidad, Cobertura cobertura) throws ValidacionException {
        this(codigo, sabor, diasAnticipacion, EstadoEncargo.SOLICITADO, cliente, cantidad, cobertura);
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidacionException {
        Validaciones.validarRango(cantidad, 6, 48, "Cantidad de unidades");
        this.cantidad = cantidad;
    }

    public Cobertura getCobertura() {
        return cobertura;
    }

    public void setCobertura(Cobertura cobertura) throws ValidacionException {
        if (cobertura == null) {
            throw new ValidacionException("Debes seleccionar la cobertura de los cupcakes.");
        }
        this.cobertura = cobertura;
    }

    /** $1.800 por unidad; con cobertura fondant se suman $500 por unidad. */
    @Override
    public int calcularPrecio() {
        int precioUnitario = PRECIO_UNIDAD;
        if (cobertura == Cobertura.FONDANT) {
            precioUnitario += RECARGO_FONDANT;
        }
        return precioUnitario * cantidad;
    }

    @Override
    public String getDetalle() {
        return cantidad + " unidades, " + cobertura.getEtiqueta().toLowerCase();
    }
}
