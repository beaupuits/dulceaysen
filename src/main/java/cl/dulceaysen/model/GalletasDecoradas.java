package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.Validaciones;

/** Galletas decoradas: el precio por galleta depende del tamaño. Llevan una temática. */
public class GalletasDecoradas extends Encargo implements Personalizable {

    public static final int PRECIO_PEQUENA = 1_200;
    public static final int PRECIO_MEDIANA = 1_800;
    public static final int PRECIO_GRANDE = 2_500;

    private int cantidad;
    private TamanoGalleta tamano;
    private Tematica tematica;

    public GalletasDecoradas(String codigo, Sabor sabor, int diasAnticipacion, EstadoEncargo estado,
                             Cliente cliente, int cantidad, TamanoGalleta tamano,
                             Tematica tematica) throws ValidacionException {
        super(codigo, TipoEncargo.GALLETAS, sabor, diasAnticipacion, estado, cliente);
        setCantidad(cantidad);
        setTamano(tamano);
        setTematica(tematica);
    }

    /** Sobrecarga para encargos nuevos (quedan en estado Solicitado). */
    public GalletasDecoradas(String codigo, Sabor sabor, int diasAnticipacion, Cliente cliente,
                             int cantidad, TamanoGalleta tamano, Tematica tematica) throws ValidacionException {
        this(codigo, sabor, diasAnticipacion, EstadoEncargo.SOLICITADO, cliente, cantidad, tamano, tematica);
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) throws ValidacionException {
        Validaciones.validarRango(cantidad, 12, 120, "Cantidad de galletas");
        this.cantidad = cantidad;
    }

    public TamanoGalleta getTamano() {
        return tamano;
    }

    public void setTamano(TamanoGalleta tamano) throws ValidacionException {
        if (tamano == null) {
            throw new ValidacionException("Debes seleccionar el tamaño de las galletas.");
        }
        this.tamano = tamano;
    }

    public Tematica getTematica() {
        return tematica;
    }

    public void setTematica(Tematica tematica) throws ValidacionException {
        if (tematica == null) {
            throw new ValidacionException("Debes seleccionar la temática de las galletas.");
        }
        this.tematica = tematica;
    }

    /** Por galleta: $1.200 pequeña, $1.800 mediana o $2.500 grande. */
    @Override
    public int calcularPrecio() {
        int precioUnitario;
        switch (tamano) {
            case PEQUENA:
                precioUnitario = PRECIO_PEQUENA;
                break;
            case MEDIANA:
                precioUnitario = PRECIO_MEDIANA;
                break;
            default:
                precioUnitario = PRECIO_GRANDE;
                break;
        }
        return precioUnitario * cantidad;
    }

    @Override
    public String getDetalle() {
        return cantidad + " galletas " + tamano.getEtiqueta().toLowerCase() + "s";
    }

    @Override
    public String getDetallePersonalizacion() {
        return "Temática: " + tematica.getEtiqueta().toLowerCase();
    }
}
