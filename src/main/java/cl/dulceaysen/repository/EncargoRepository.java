package cl.dulceaysen.repository;

import cl.dulceaysen.dao.EncargoDAO;
import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.RegistroDuplicadoException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Encargo;
import cl.dulceaysen.model.EstadoEncargo;
import cl.dulceaysen.model.Personalizable;
import cl.dulceaysen.model.TipoEncargo;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository de encargos: centraliza las operaciones sobre la colección y delega la
 * persistencia en un {@link EncargoDAO}. Es lo único que ve el controlador.
 * La colección es un mapa por código porque el código es único y se busca por él.
 */
public class EncargoRepository {

    private static final int NUMERO_MAXIMO = 9999;

    private final EncargoDAO dao;
    private final Map<String, Encargo> encargos = new LinkedHashMap<>();

    public EncargoRepository(EncargoDAO dao) {
        this.dao = dao;
    }

    /** Recarga la colección desde la base de datos. */
    public void cargar() throws PersistenciaException {
        List<Encargo> desdeBD = dao.listar();
        encargos.clear();
        for (Encargo encargo : desdeBD) {
            encargos.put(encargo.getCodigo(), encargo);
        }
    }

    public List<Encargo> listar() {
        return new ArrayList<>(encargos.values());
    }

    public Encargo buscarPorCodigo(String codigo) {
        return encargos.get(codigo);
    }

    public void agregar(Encargo encargo) throws ValidacionException, PersistenciaException {
        if (encargos.containsKey(encargo.getCodigo()) || dao.existeCodigo(encargo.getCodigo())) {
            throw new RegistroDuplicadoException("El código " + encargo.getCodigo() + " ya está registrado.");
        }
        if (!dao.insertar(encargo)) {
            throw new PersistenciaException("La base de datos no registró el encargo " + encargo.getCodigo() + ".");
        }
        encargos.put(encargo.getCodigo(), encargo);
    }

    /** Actualiza los datos editables de un encargo existente (el código y el estado no cambian aquí). */
    public void actualizar(Encargo encargo) throws ValidacionException, PersistenciaException {
        Encargo actual = encargos.get(encargo.getCodigo());
        if (actual == null) {
            throw new ValidacionException("El encargo " + encargo.getCodigo() + " no existe.");
        }
        if (actual.getEstado().esFinal()) {
            throw new ValidacionException("El encargo " + encargo.getCodigo()
                    + " ya fue entregado y no se puede modificar.");
        }
        if (!dao.actualizar(encargo)) {
            throw new PersistenciaException("La base de datos no actualizó el encargo " + encargo.getCodigo() + ".");
        }
        encargos.put(encargo.getCodigo(), encargo);
    }

    public void eliminar(String codigo) throws ValidacionException, PersistenciaException {
        if (!encargos.containsKey(codigo)) {
            throw new ValidacionException("El encargo " + codigo + " no existe.");
        }
        if (!dao.eliminar(codigo)) {
            throw new PersistenciaException("La base de datos no eliminó el encargo " + codigo + ".");
        }
        encargos.remove(codigo);
    }

    /** Avanza el encargo al estado siguiente: primero persiste y luego actualiza el objeto. */
    public void avanzarEstado(String codigo) throws ValidacionException, PersistenciaException {
        Encargo encargo = encargos.get(codigo);
        if (encargo == null) {
            throw new ValidacionException("El encargo " + codigo + " no existe.");
        }
        EstadoEncargo siguiente = encargo.getEstado().siguiente();
        if (!dao.actualizarEstado(codigo, siguiente)) {
            throw new PersistenciaException("La base de datos no cambió el estado del encargo " + codigo + ".");
        }
        encargo.avanzarEstado();
    }

    /** Propone el siguiente código libre para un tipo, por ejemplo TOR-0126. */
    public String siguienteCodigo(TipoEncargo tipo) throws ValidacionException {
        int mayor = 0;
        for (String codigo : encargos.keySet()) {
            if (codigo.startsWith(tipo.getPrefijo() + "-")) {
                mayor = Math.max(mayor, Integer.parseInt(codigo.substring(4)));
            }
        }
        if (mayor >= NUMERO_MAXIMO) {
            throw new ValidacionException("Se agotaron los códigos disponibles para " + tipo.getEtiqueta() + ".");
        }
        return String.format("%s-%04d", tipo.getPrefijo(), mayor + 1);
    }

    /**
     * Suma el precio de todos los encargos. Es polimórfico: cada elemento calcula su
     * precio con la regla de su propio tipo.
     */
    public long calcularTotal() {
        long total = 0;
        for (Encargo encargo : encargos.values()) {
            total += encargo.calcularPrecio();
        }
        return total;
    }

    /** Cuenta los encargos por estado (incluye los estados con cero encargos). */
    public Map<EstadoEncargo, Integer> contarPorEstado() {
        Map<EstadoEncargo, Integer> conteo = new EnumMap<>(EstadoEncargo.class);
        for (EstadoEncargo estado : EstadoEncargo.values()) {
            conteo.put(estado, 0);
        }
        for (Encargo encargo : encargos.values()) {
            conteo.merge(encargo.getEstado(), 1, Integer::sum);
        }
        return conteo;
    }

    /**
     * Textos de decoración de los encargos pendientes de entrega que implementan
     * {@link Personalizable}. Los cupcakes quedan fuera porque no lo implementan.
     */
    public List<String> hojaDeDecoracion() {
        List<String> lineas = new ArrayList<>();
        for (Encargo encargo : encargos.values()) {
            if (encargo instanceof Personalizable && !encargo.getEstado().esFinal()) {
                lineas.add(encargo.getCodigo() + " - " + ((Personalizable) encargo).getDetallePersonalizacion());
            }
        }
        return lineas;
    }
}
