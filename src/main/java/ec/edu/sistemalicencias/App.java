package ec.edu.sistemalicencias;

import ec.edu.sistemalicencias.config.DatabaseConfig;
import java.sql.Connection;

public class App {

    public static void main(String[] args) {

        Connection con = DatabaseConfig.getConnection();

        if (con != null) {
            System.out.println("✔ Conexión exitosa a PostgreSQL");
        } else {
            System.out.println("❌ Falló la conexión");
        }
    }
}
