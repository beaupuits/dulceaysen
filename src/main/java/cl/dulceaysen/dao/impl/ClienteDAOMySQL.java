package cl.dulceaysen.dao.impl;

import cl.dulceaysen.dao.ClienteDAO;
import cl.dulceaysen.db.ConexionBD;
import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementación MySQL de {@link ClienteDAO}. Todas las sentencias son parametrizadas. */
public class ClienteDAOMySQL implements ClienteDAO {

    private static final String SQL_LISTAR =
            "SELECT rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre, telefono FROM cliente WHERE rut = ?";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE cliente SET nombre = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM cliente WHERE rut = ?";
    private static final String SQL_CONTAR_ENCARGOS =
            "SELECT COUNT(*) FROM encargo WHERE rut_cliente = ?";

    @Override
    public List<Cliente> listar() throws PersistenciaException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                clientes.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la lista de clientes.", e);
        }
        return clientes;
    }

    @Override
    public Optional<Cliente> buscarPorRut(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el cliente " + rut + ".", e);
        }
    }

    @Override
    public boolean insertar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo guardar el cliente " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public boolean actualizar(Cliente cliente) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getTelefono());
            ps.setString(3, cliente.getRut());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el cliente " + cliente.getRut() + ".", e);
        }
    }

    @Override
    public boolean eliminar(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, rut);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el cliente " + rut + ".", e);
        }
    }

    @Override
    public int contarEncargos(String rut) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_CONTAR_ENCARGOS)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron contar los encargos del cliente " + rut + ".", e);
        }
    }

    /** Convierte la fila actual en un objeto Cliente. */
    private Cliente mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            return new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
        } catch (ValidacionException e) {
            throw new PersistenciaException("Hay un cliente con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
