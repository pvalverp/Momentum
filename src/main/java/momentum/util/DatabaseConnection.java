package momentum.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Componente utilitario para la gestión de la conexión a MySQL mediante JDBC.
 * Implementa el patrón Singleton para mantener una única conexión activa.
 */
public class DatabaseConnection {

    private static Connection connection;
    private static String url;
    private static String user;
    private static String password;

    static {
        loadProperties();
    }

    private DatabaseConnection() {}

    private static void loadProperties() {
        Properties props = new Properties();
        try (InputStream is = DatabaseConnection.class
                .getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (is != null) {
                props.load(is);
                url      = props.getProperty("db.url");
                user     = props.getProperty("db.user");
                password = props.getProperty("db.password", "");
            } else {
                // Valores por defecto si no se encuentra el archivo
                url      = "jdbc:mysql://localhost:3306/momentum_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                user     = "root";
                password = "";
            }
        } catch (IOException e) {
            System.err.println("No se pudo cargar db.properties: " + e.getMessage());
        }
    }

    /**
     * Retorna la conexión activa. Si está cerrada o nula, crea una nueva.
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }

    /**
     * Permite configurar las credenciales en tiempo de ejecución.
     */
    public static void configure(String dbUrl, String dbUser, String dbPassword) {
        url      = dbUrl;
        user     = dbUser;
        password = dbPassword;
        connection = null; // forzar reconexión
    }

    /**
     * Cierra la conexión activa de forma segura.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            } finally {
                connection = null;
            }
        }
    }

    /**
     * Verifica si la conexión está disponible.
     */
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }
}
