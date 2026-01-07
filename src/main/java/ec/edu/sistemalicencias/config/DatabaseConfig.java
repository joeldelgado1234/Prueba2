package ec.edu.sistemalicencias.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConfig {

    // Cambia estos valores por los de Railway
    private static final String URL = "jdbc:postgresql://trolley.proxy.rlwy.net:29305/railway";
    private static final String USER = "postgres";
    private static final String PASSWORD = "IfPomqfhwBlqCZWfVkOHfgPhQShDdISU";

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.out.println("Error al conectar a PostgreSQL");
            e.printStackTrace();
            return null;
        }
    }
}
