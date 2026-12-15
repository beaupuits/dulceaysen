package cl.dulceaysen.model;

import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.util.Validaciones;

/**
 * Clase abstracta base de todos los encargos de la pastelería (regla C1).
 * Concentra los datos comunes (código, sabor, días de anticipación, estado y cliente)
 * y obliga a cada tipo derivado a definir su propia regla de precio ({@link #calcularPrecio()}).
 */
public abstract class Encargo {

    public static final int DIAS_MIN = 1;
    public static final int DIAS_MAX = 30;

    private final String codigo;
    private final TipoEncargo tipo;
    private Sabor sabor;
    private int diasAnticipacion;
    private EstadoEncargo estado;
    private Cliente cliente;

    /** Constructor completo: usado al reconstruir un encargo existente desde la base de datos. */
    protected Encargo(String codigo, TipoEncargo tipo, Sabor sabor, int diasAnticipacion,
                      EstadoEncargo estado, Cliente cliente) throws ValidacionException {
        Validaciones.validarCodigo(codigo, tipo);
        this.codigo = codigo;
        this.tipo = tipo;
        setSabor(sabor);
        setDiasAnticipacion(diasAnticipacion);
        setCliente(cliente);
        if (estado == null) {
            throw new ValidacionException("El estado del encargo es obligatorio.");
        }
        this.estado = estado;
    }

    /** Sobrecarga: un encargo nuevo siempre se registra en estado Solicitado (regla C6). */
    protected Encargo(String codigo, TipoEncargo tipo, Sabor sabor, int diasAnticipacion,
                      Cliente cliente) throws ValidacionException {
        this(codigo, tipo, sabor, diasAnticipacion, EstadoEncargo.SOLICITADO, cliente);
    }

    /** @return el precio del encargo en pesos chilenos; cada tipo aplica su propia regla (regla C2). */
    public abstract int calcularPrecio();

    /** @return resumen de los datos propios del tipo, para mostrar en la tabla. */
    public abstract String getDetalle();

    public String getCodigo() {
        return codigo;
    }

    public TipoEncargo getTipo() {
        return tipo;
    }

    public Sabor getSabor() {
        return sabor;
    }

    public void setSabor(Sabor sabor) throws ValidacionException {
        if (sabor == null) {
            throw new ValidacionException("Debes seleccionar un sabor.");
        }
        this.sabor = sabor;
    }

    public int getDiasAnticipacion() {
        return diasAnticipacion;
    }

    public void setDiasAnticipacion(int diasAnticipacion) throws ValidacionException {
        Validaciones.validarRango(diasAnticipacion, DIAS_MIN, DIAS_MAX, "Días de anticipación");
        this.diasAnticipacion = diasAnticipacion;
    }

    public EstadoEncargo getEstado() {
        return estado;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) throws ValidacionException {
        if (cliente == null) {
            throw new ValidacionException("Debes seleccionar el cliente del encargo.");
        }
        this.cliente = cliente;
    }

    /**
     * Pasa el encargo al estado siguiente (regla C6: solo se avanza, nunca se retrocede).
     *
     * @throws ValidacionException si ya está Entregado
     */
    public void avanzarEstado() throws ValidacionException {
        this.estado = estado.siguiente();
    }

    @Override
    public String toString() {
        return codigo + " - " + tipo.getEtiqueta() + " (" + estado.getEtiqueta() + ")";
    }
}
