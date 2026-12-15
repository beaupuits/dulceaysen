package cl.dulceaysen.db;

import cl.dulceaysen.exception.PersistenciaException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Clase dedicada a la gestión de la conexión con MySQL. Centraliza los parámetros de
 * configuración y expone los métodos para obtener y cerrar la conexión.
 *
 * Los valores por defecto sirven para un MySQL local; pueden sobrescribirse con las
 * variables de entorno DB_URL, DB_USER y DB_PASSWORD sin tocar el código.
 */
public final class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3015/dulce_aysen?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&serverTimezone=America/Santiago&characterEncoding=UTF-8";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "root";

    private static final String URL = valor("DB_URL", URL_POR_DEFECTO);
    private static final String USUARIO = valor("DB_USER", USUARIO_POR_DEFECTO);
    private static final String CLAVE = valor("DB_PASSWORD", CLAVE_POR_DEFECTO);

    private ConexionBD() {
    }

    private static String valor(String variable, String porDefecto) {
        String valor = System.getenv(variable);
        return (valor == null || valor.isBlank()) ? porDefecto : valor;
    }

    /**
     * Abre una nueva conexión. Quien la solicita es responsable de cerrarla
     * (idealmente con try-with-resources o con {@link #cerrar(Connection)}).
     */
    public static Connection obtenerConexion() throws PersistenciaException {
        try {
            return DriverManager.getConnection(URL, USUARIO, CLAVE);
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo conectar a la base de datos. Verifica que MySQL esté "
                    + "encendido y que las credenciales sean correctas.", e);
        }
    }

    /** Cierra la conexión si está abierta; ignora el valor null para poder usarse en bloques finally. */
    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.err.println("Advertencia: no se pudo cerrar la conexión: " + e.getMessage());
        }
    }
}
