package cl.duoc.makerforge.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL = "jdbc:mysql://localhost:3306/makerforge?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Santiago";
    private static final String USER = "root";
    private static final String PASSWORD = "MARtin2007";

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC de MySQL (mysql-connector-j) en el proyecto.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}