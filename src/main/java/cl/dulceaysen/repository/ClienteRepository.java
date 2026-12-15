package cl.dulceaysen.repository;

import cl.dulceaysen.dao.ClienteDAO;
import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.RegistroDuplicadoException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repository de clientes: centraliza las operaciones sobre la colección de clientes y
 * delega la persistencia en un {@link ClienteDAO} (se conoce solo la interfaz).
 * El mapa por RUT permite buscar y verificar unicidad sin recorrer toda la lista.
 */
public class ClienteRepository {

    private final ClienteDAO dao;
    private final Map<String, Cliente> clientes = new LinkedHashMap<>();

    public ClienteRepository(ClienteDAO dao) {
        this.dao = dao;
    }

    /** Recarga la colección desde la base de datos. */
    public void cargar() throws PersistenciaException {
        List<Cliente> desdeBD = dao.listar();
        clientes.clear();
        for (Cliente cliente : desdeBD) {
            clientes.put(cliente.getRut(), cliente);
        }
    }

    public List<Cliente> listar() {
        return new ArrayList<>(clientes.values());
    }

    public Cliente buscarPorRut(String rut) {
        return clientes.get(rut);
    }

    public void agregar(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (clientes.containsKey(cliente.getRut()) || dao.buscarPorRut(cliente.getRut()).isPresent()) {
            throw new RegistroDuplicadoException("Ya existe un cliente con el RUT " + cliente.getRut() + ".");
        }
        if (!dao.insertar(cliente)) {
            throw new PersistenciaException("La base de datos no registró al cliente " + cliente.getRut() + ".");
        }
        clientes.put(cliente.getRut(), cliente);
    }

    /** Actualiza nombre y teléfono; el RUT no se puede modificar. */
    public void actualizar(Cliente cliente) throws ValidacionException, PersistenciaException {
        if (!clientes.containsKey(cliente.getRut())) {
            throw new ValidacionException("El cliente " + cliente.getRut() + " no existe.");
        }
        if (!dao.actualizar(cliente)) {
            throw new PersistenciaException("La base de datos no actualizó al cliente " + cliente.getRut() + ".");
        }
        clientes.put(cliente.getRut(), cliente);
    }

    public void eliminar(String rut) throws ValidacionException, PersistenciaException {
        if (!clientes.containsKey(rut)) {
            throw new ValidacionException("El cliente " + rut + " no existe.");
        }
        int encargos = dao.contarEncargos(rut);
        if (encargos > 0) {
            throw new ValidacionException("No se puede eliminar al cliente porque tiene " + encargos
                    + (encargos == 1 ? " encargo registrado." : " encargos registrados."));
        }
        if (!dao.eliminar(rut)) {
            throw new PersistenciaException("La base de datos no eliminó al cliente " + rut + ".");
        }
        clientes.remove(rut);
    }
}
