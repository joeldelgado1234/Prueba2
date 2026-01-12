package ec.edu.sistemalicencias.config;

import ec.edu.sistemalicencias.model.exceptions.BaseDatosException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    // Singleton
    private static DatabaseConfig instancia;

    // Datos conexión Railway PostgreSQL
    private final String url = "jdbc:postgresql://mainline.proxy.rlwy.net:14243/railway";
    private final String usuario = "postgres";
    private final String password = "blbdEMGoRjnBXQfpqMWsliENqFoVrmSq";
    private final String driver = "org.postgresql.Driver";

    private DatabaseConfig() {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            System.err.println("Error al cargar el driver de PostgreSQL: " + e.getMessage());
        }
    }

    public static synchronized DatabaseConfig getInstance() {
        if (instancia == null) {
            instancia = new DatabaseConfig();
        }
        return instancia;
    }

    public Connection obtenerConexion() throws BaseDatosException {
        try {
            Connection conexion = DriverManager.getConnection(url, usuario, password);
            conexion.setAutoCommit(true);
            return conexion;

        } catch (SQLException e) {
            throw new BaseDatosException(
                    "Error al conectar a PostgreSQL: " + e.getMessage(),
                    e
            );
        }
    }

    public void cerrarConexion(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    public boolean verificarConexion() {
        try (Connection conn = obtenerConexion()) {
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            System.err.println("Error al verificar conexión: " + e.getMessage());
            return false;
        }
    }
}
