package inc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnDb {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/FREEPDB1"; 
    private static final String USER = "faniry";
    private static final String PASS = "faniry";

    public static Connection connectDb() {
        Connection conn = null;
        try {
            // Charger le driver Oracle
            Class.forName("oracle.jdbc.driver.OracleDriver");
            conn = DriverManager.getConnection(URL, USER, PASS);
            System.out.println("Connexion réussie !");
        } catch (ClassNotFoundException e) {
            System.out.println("Driver Oracle introuvable : " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Erreur connexion : " + e.getMessage());
        }
        return conn;
    }
}