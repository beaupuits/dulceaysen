package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.Validaciones;

/** Torta: se cobra por porción y por cada piso adicional. Lleva un mensaje escrito. */
public class Torta extends Encargo implements Personalizable {

    public static final int PRECIO_BASE = 18_000;
    public static final int PRECIO_PORCION = 1_500;
    public static final int PRECIO_PISO_ADICIONAL = 8_000;

    private int porciones;
    private int pisos;
    private String mensaje;

    public Torta(String codigo, Sabor sabor, int diasAnticipacion, EstadoEncargo estado, Cliente cliente,
                 int porciones, int pisos, String mensaje) throws ValidacionException {
        super(codigo, TipoEncargo.TORTA, sabor, diasAnticipacion, estado, cliente);
        setPorciones(porciones);
        setPisos(pisos);
        setMensaje(mensaje);
    }

    /** Sobrecarga para encargos nuevos (quedan en estado Solicitado). */
    public Torta(String codigo, Sabor sabor, int diasAnticipacion, Cliente cliente,
                 int porciones, int pisos, String mensaje) throws ValidacionException {
        this(codigo, sabor, diasAnticipacion, EstadoEncargo.SOLICITADO, cliente, porciones, pisos, mensaje);
    }

    public int getPorciones() {
        return porciones;
    }

    public void setPorciones(int porciones) throws ValidacionException {
        Validaciones.validarRango(porciones, 8, 60, "Porciones");
        this.porciones = porciones;
    }

    public int getPisos() {
        return pisos;
    }

    public void setPisos(int pisos) throws ValidacionException {
        Validaciones.validarRango(pisos, 1, 4, "Pisos");
        this.pisos = pisos;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) throws ValidacionException {
        Validaciones.validarRango(mensaje, 3, 30, "Mensaje de la torta");
        this.mensaje = mensaje.trim();
    }

    /** $18.000 + $1.500 por porción + $8.000 por cada piso adicional (desde el segundo). */
    @Override
    public int calcularPrecio() {
        return PRECIO_BASE + PRECIO_PORCION * porciones + PRECIO_PISO_ADICIONAL * (pisos - 1);
    }

    @Override
    public String getDetalle() {
        return porciones + " porciones, " + pisos + (pisos == 1 ? " piso" : " pisos");
    }

    @Override
    public String getDetallePersonalizacion() {
        return "Mensaje: \"" + mensaje + "\"";
    }
}
