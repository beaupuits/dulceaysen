package cl.dulceaysen.dao.impl;

import cl.dulceaysen.dao.EncargoDAO;
import cl.dulceaysen.db.ConexionBD;
import cl.dulceaysen.exception.PersistenciaException;
import cl.dulceaysen.exception.ValidacionException;
import cl.dulceaysen.model.Cliente;
import cl.dulceaysen.model.Cobertura;
import cl.dulceaysen.model.Cupcakes;
import cl.dulceaysen.model.Encargo;
import cl.dulceaysen.model.EstadoEncargo;
import cl.dulceaysen.model.GalletasDecoradas;
import cl.dulceaysen.model.Sabor;
import cl.dulceaysen.model.TamanoGalleta;
import cl.dulceaysen.model.Tematica;
import cl.dulceaysen.model.TipoEncargo;
import cl.dulceaysen.model.Torta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación MySQL de {@link EncargoDAO}. Los encargos se guardan en una tabla base
 * ({@code encargo}) más una tabla de detalle por tipo ({@code torta}, {@code cupcakes},
 * {@code galletas}). Las escrituras que tocan dos tablas se ejecutan en una transacción.
 */
public class EncargoDAOMySQL implements EncargoDAO {

    private static final String SQL_SELECT =
            "SELECT e.codigo, e.tipo, e.sabor, e.dias_anticipacion, e.estado, "
                    + "c.rut, c.nombre, c.telefono, "
                    + "t.porciones, t.pisos, t.mensaje, "
                    + "cu.cantidad AS cup_cantidad, cu.cobertura, "
                    + "g.cantidad AS gal_cantidad, g.tamano, g.tematica "
                    + "FROM encargo e "
                    + "JOIN cliente c ON c.rut = e.rut_cliente "
                    + "LEFT JOIN torta t ON t.codigo = e.codigo "
                    + "LEFT JOIN cupcakes cu ON cu.codigo = e.codigo "
                    + "LEFT JOIN galletas g ON g.codigo = e.codigo ";
    private static final String SQL_LISTAR = SQL_SELECT + "ORDER BY e.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT + "WHERE e.codigo = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM encargo WHERE codigo = ?";

    private static final String SQL_INSERTAR_BASE =
            "INSERT INTO encargo (codigo, tipo, sabor, dias_anticipacion, estado, rut_cliente) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERTAR_TORTA =
            "INSERT INTO torta (codigo, porciones, pisos, mensaje) VALUES (?, ?, ?, ?)";
    private static final String SQL_INSERTAR_CUPCAKES =
            "INSERT INTO cupcakes (codigo, cantidad, cobertura) VALUES (?, ?, ?)";
    private static final String SQL_INSERTAR_GALLETAS =
            "INSERT INTO galletas (codigo, cantidad, tamano, tematica) VALUES (?, ?, ?, ?)";

    private static final String SQL_ACTUALIZAR_BASE =
            "UPDATE encargo SET sabor = ?, dias_anticipacion = ?, rut_cliente = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_TORTA =
            "UPDATE torta SET porciones = ?, pisos = ?, mensaje = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_CUPCAKES =
            "UPDATE cupcakes SET cantidad = ?, cobertura = ? WHERE codigo = ?";
    private static final String SQL_ACTUALIZAR_GALLETAS =
            "UPDATE galletas SET cantidad = ?, tamano = ?, tematica = ? WHERE codigo = ?";

    private static final String SQL_ACTUALIZAR_ESTADO = "UPDATE encargo SET estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM encargo WHERE codigo = ?";

    // ------------------------------------------------------------------ consultas

    @Override
    public List<Encargo> listar() throws PersistenciaException {
        List<Encargo> encargos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                encargos.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo leer la lista de encargos.", e);
        }
        return encargos;
    }

    @Override
    public Optional<Encargo> buscarPorCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el encargo " + codigo + ".", e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo verificar el código " + codigo + ".", e);
        }
    }

    // ------------------------------------------------------------------ escrituras

    @Override
    public boolean insertar(Encargo encargo) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);
            boolean ok;
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_BASE)) {
                ps.setString(1, encargo.getCodigo());
                ps.setString(2, encargo.getTipo().name());
                ps.setString(3, encargo.getSabor().name());
                ps.setInt(4, encargo.getDiasAnticipacion());
                ps.setString(5, encargo.getEstado().name());
                ps.setString(6, encargo.getCliente().getRut());
                ok = ps.executeUpdate() == 1;
            }
            ok = ok && insertarDetalle(con, encargo);
            if (ok) {
                con.commit();
            } else {
                con.rollback();
            }
            return ok;
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("No se pudo guardar el encargo " + encargo.getCodigo() + ".", e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public boolean actualizar(Encargo encargo) throws PersistenciaException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);
            boolean ok;
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_BASE)) {
                ps.setString(1, encargo.getSabor().name());
                ps.setInt(2, encargo.getDiasAnticipacion());
                ps.setString(3, encargo.getCliente().getRut());
                ps.setString(4, encargo.getCodigo());
                ok = ps.executeUpdate() == 1;
            }
            ok = ok && actualizarDetalle(con, encargo);
            if (ok) {
                con.commit();
            } else {
                con.rollback();
            }
            return ok;
        } catch (SQLException e) {
            deshacer(con);
            throw new PersistenciaException("No se pudo actualizar el encargo " + encargo.getCodigo() + ".", e);
        } finally {
            ConexionBD.cerrar(con);
        }
    }

    @Override
    public boolean actualizarEstado(String codigo, EstadoEncargo nuevoEstado) throws PersistenciaException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo cambiar el estado del encargo " + codigo + ".", e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws PersistenciaException {
        // El detalle por tipo se elimina solo gracias a ON DELETE CASCADE.
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el encargo " + codigo + ".", e);
        }
    }

    // ------------------------------------------------------------------ apoyo

    private boolean insertarDetalle(Connection con, Encargo encargo) throws SQLException {
        if (encargo instanceof Torta) {
            Torta torta = (Torta) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_TORTA)) {
                ps.setString(1, torta.getCodigo());
                ps.setInt(2, torta.getPorciones());
                ps.setInt(3, torta.getPisos());
                ps.setString(4, torta.getMensaje());
                return ps.executeUpdate() == 1;
            }
        } else if (encargo instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_CUPCAKES)) {
                ps.setString(1, cupcakes.getCodigo());
                ps.setInt(2, cupcakes.getCantidad());
                ps.setString(3, cupcakes.getCobertura().name());
                return ps.executeUpdate() == 1;
            }
        } else if (encargo instanceof GalletasDecoradas) {
            GalletasDecoradas galletas = (GalletasDecoradas) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERTAR_GALLETAS)) {
                ps.setString(1, galletas.getCodigo());
                ps.setInt(2, galletas.getCantidad());
                ps.setString(3, galletas.getTamano().name());
                ps.setString(4, galletas.getTematica().name());
                return ps.executeUpdate() == 1;
            }
        }
        return false;
    }

    private boolean actualizarDetalle(Connection con, Encargo encargo) throws SQLException {
        if (encargo instanceof Torta) {
            Torta torta = (Torta) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_TORTA)) {
                ps.setInt(1, torta.getPorciones());
                ps.setInt(2, torta.getPisos());
                ps.setString(3, torta.getMensaje());
                ps.setString(4, torta.getCodigo());
                return ps.executeUpdate() == 1;
            }
        } else if (encargo instanceof Cupcakes) {
            Cupcakes cupcakes = (Cupcakes) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_CUPCAKES)) {
                ps.setInt(1, cupcakes.getCantidad());
                ps.setString(2, cupcakes.getCobertura().name());
                ps.setString(3, cupcakes.getCodigo());
                return ps.executeUpdate() == 1;
            }
        } else if (encargo instanceof GalletasDecoradas) {
            GalletasDecoradas galletas = (GalletasDecoradas) encargo;
            try (PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR_GALLETAS)) {
                ps.setInt(1, galletas.getCantidad());
                ps.setString(2, galletas.getTamano().name());
                ps.setString(3, galletas.getTematica().name());
                ps.setString(4, galletas.getCodigo());
                return ps.executeUpdate() == 1;
            }
        }
        return false;
    }

    private void deshacer(Connection con) {
        if (con == null) {
            return;
        }
        try {
            con.rollback();
        } catch (SQLException e) {
            System.err.println("Advertencia: no se pudo deshacer la transacción: " + e.getMessage());
        }
    }

    /** Convierte la fila actual (encargo + detalle + cliente) en el objeto del subtipo correspondiente. */
    private Encargo mapear(ResultSet rs) throws SQLException, PersistenciaException {
        try {
            Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
            String codigo = rs.getString("codigo");
            Sabor sabor = Sabor.valueOf(rs.getString("sabor"));
            int dias = rs.getInt("dias_anticipacion");
            EstadoEncargo estado = EstadoEncargo.valueOf(rs.getString("estado"));

            switch (TipoEncargo.valueOf(rs.getString("tipo"))) {
                case TORTA:
                    return new Torta(codigo, sabor, dias, estado, cliente,
                            rs.getInt("porciones"), rs.getInt("pisos"), rs.getString("mensaje"));
                case CUPCAKES:
                    return new Cupcakes(codigo, sabor, dias, estado, cliente,
                            rs.getInt("cup_cantidad"), Cobertura.valueOf(rs.getString("cobertura")));
                default:
                    return new GalletasDecoradas(codigo, sabor, dias, estado, cliente,
                            rs.getInt("gal_cantidad"), TamanoGalleta.valueOf(rs.getString("tamano")),
                            Tematica.valueOf(rs.getString("tematica")));
            }
        } catch (ValidacionException | IllegalArgumentException e) {
            throw new PersistenciaException("Hay un encargo con datos inválidos en la base de datos: "
                    + e.getMessage(), e);
        }
    }
}
