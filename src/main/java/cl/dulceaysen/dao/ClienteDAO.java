package cl.dulceaysen.dao;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.model.Cliente;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos para los clientes. */
public interface ClienteDAO {

    List<Cliente> listar() throws PersistenciaException;

    Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException;

    /** @return true si se insertó exactamente una fila */
    boolean insertar(Cliente cliente) throws PersistenciaException;

    /** @return true si se actualizó exactamente una fila */
    boolean actualizar(Cliente cliente) throws PersistenciaException;

    /** @return true si se eliminó exactamente una fila */
    boolean eliminar(String rut) throws PersistenciaException;

    /** @return cantidad de encargos asociados al cliente */
    int contarEncargos(String rut) throws PersistenciaException;
}
