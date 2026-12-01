package cl.duoc.audionorte.database;

import java.sql.SQLException;

public final class TestConexion {

    private TestConexion() {
    }

    public static void main(String[] args) {
        System.out.println("URL configurada: " + DatabaseConnection.getUrl());
        try {
            if (DatabaseConnection.probarConexion()) {
                System.out.println("Conexión exitosa a MySQL.");
            } else {
                System.out.println("El servidor no confirmó una conexión válida.");
            }
        } catch (SQLException e) {
            System.out.println("Error de conexión: " + e.getMessage());
            if (e.getCause() != null) {
                System.out.println("Detalle: " + e.getCause().getMessage());
            }
        }
    }
}
