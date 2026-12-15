package cl.dulceaysen.dao;

import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.model.Encargo;
import cl.dulceaysen.model.EstadoEncargo;

import java.util.List;
import java.util.Optional;

/** Contrato de acceso a datos para los encargos (todos los tipos). */
public interface EncargoDAO {

    List<Encargo> listar() throws PersistenciaException;

    Optional<Encargo> buscarPorCodigo(String codigo) throws PersistenciaException;

    boolean existeCodigo(String codigo) throws PersistenciaException;

    /** @return true si se insertó el encargo y su detalle según tipo */
    boolean insertar(Encargo encargo) throws PersistenciaException;

    /** Actualiza los datos editables del encargo (no el código, no el estado). */
    boolean actualizar(Encargo encargo) throws PersistenciaException;

    boolean actualizarEstado(String codigo, EstadoEncargo nuevoEstado) throws PersistenciaException;

    boolean eliminar(String codigo) throws PersistenciaException;
}
