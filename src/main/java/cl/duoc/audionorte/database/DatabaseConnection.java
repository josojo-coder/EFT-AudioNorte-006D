package cl.duoc.audionorte.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final String RUTA_CONFIG = "/cl/duoc/audionorte/config/bd.properties";
    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/audionorte?useUnicode=true&characterEncoding=UTF-8";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "";

    private static final Properties CONFIG = cargarConfiguracion();

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = CONFIG.getProperty("db.url", URL_POR_DEFECTO);
        String usuario = CONFIG.getProperty("db.usuario", USUARIO_POR_DEFECTO);
        String clave = CONFIG.getProperty("db.clave", CLAVE_POR_DEFECTO);
        try {
            return DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            throw new SQLException(
                    "No se pudo conectar a MySQL. Verifique que el servicio esté activo, "
                            + "que la base 'audionorte' exista y que los datos de "
                            + RUTA_CONFIG + " sean correctos.", e);
        }
    }

    public static boolean probarConexion() throws SQLException {
        Connection conexion = null;
        try {
            conexion = getConnection();
            return conexion.isValid(3);
        } finally {
            cerrar(conexion);
        }
    }

    /**
     * Cierra una conexión JDBC centralizando la liberación del recurso.
     * Acepta {@code null} para simplificar los bloques {@code finally}.
     */
    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.err.println("[AudioNorte] No se pudo cerrar la conexión: " + e.getMessage());
        }
    }

    public static String getUrl() {
        return CONFIG.getProperty("db.url", URL_POR_DEFECTO);
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = DatabaseConnection.class.getResourceAsStream(RUTA_CONFIG)) {
            if (entrada != null) {
                propiedades.load(entrada);
            }
        } catch (IOException e) {
            throw new IllegalStateException(
                    "No se pudo leer la configuración de base de datos: " + RUTA_CONFIG, e);
        }
        return propiedades;
    }
}
