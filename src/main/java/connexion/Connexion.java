package main.java.connexion;

import java.sql.Connection;
import java.sql.DriverManager;


public class Connexion {
    private static String url = "jdbc:oracle:thin:@//localhost:1521/EE.oracle.docker";
    private static String username = "impot";
    private static String password = "impot";

    public static  Connection getConnection() throws Exception {
        Class.forName("oracle.jdbc.OracleDriver");
        return DriverManager.getConnection(url, username, password);
    }
}