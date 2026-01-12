package ec.edu.sistemalicencias;

import ec.edu.sistemalicencias.config.DatabaseConfig;

import java.sql.Connection;

public class TestConexion {
    public static void main(String[] args) {

        try (Connection connection = DatabaseConfig.getInstance().obtenerConexion()) {
            System.out.println("Conexión exitosa a PostgreSQL!");
        } catch (Exception e) {
            System.out.println("Error en la conexión:");
            e.printStackTrace();
        }
    }
}
