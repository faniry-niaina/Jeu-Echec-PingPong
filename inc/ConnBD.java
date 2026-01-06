package inc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnBD {

    public static Connection connect() {
        String host = "localhost";
        String dbname = "banques";
        String user = "root";
        String pass = "";
        String url = "jdbc:mysql://" + host + "/" + dbname + "?useSSL=false&serverTimezone=UTC";

        try {
            // Charger le driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection conn = DriverManager.getConnection(url, user, pass);
            // System.out.println("✅ Connexion réussie à la base de données !");
            return conn;
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver JDBC non trouvé : " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("❌ Erreur SQL : " + e.getMessage());
        }

        return null;
    }
}