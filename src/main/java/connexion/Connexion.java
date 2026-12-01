package connexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import exception.ImpotException;

public class Connexion {
    private static String url = "jdbc:oracle:thin:@//localhost:1521/EE.oracle.docker";
    private static String username = "impot";
    private static String password = "impot";

    public static Connection getConnection() throws ImpotException {
        try {
            Class.forName("oracle.jdbc.OracleDriver");
            return DriverManager.getConnection(url, username, password);
        } catch (ClassNotFoundException e) {
            throw new ImpotException("Driver Oracle introuvable : vérifiez le jar ojdbc dans WEB-INF/lib", null, e);
        } catch (SQLException e) {
            throw new ImpotException("Connexion à la base impossible : " + e.getMessage(), null, e);
        }
    }
}