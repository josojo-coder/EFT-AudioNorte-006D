package cl.duoc.audionorte.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Conexión JDBC centralizada. Los parámetros se leen de
 * {@code /cl/duoc/audionorte/config/bd.properties}; si el archivo no existe
 * se usan valores locales por defecto.
 */
public final class DatabaseConnection {

    private static final String RUTA_CONFIG = "/cl/duoc/audionorte/config/bd.properties";
    private static final String URL_POR_DEFECTO =
            "jdbc:mysql://localhost:3306/audionorte?useUnicode=true&characterEncoding=UTF-8";
    private static final String USUARIO_POR_DEFECTO = "root";
    private static final String CLAVE_POR_DEFECTO = "";

    private static final Properties CONFIG = cargarConfiguracion();

    private DatabaseConnection() {
        // Clase utilitaria: no se instancia.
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

    /** Abre y cierra una conexión de prueba. Devuelve true si el servidor responde. */
    public static boolean probarConexion() throws SQLException {
        try (Connection conexion = getConnection()) {
            return conexion.isValid(3);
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
