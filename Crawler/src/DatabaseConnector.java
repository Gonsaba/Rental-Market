import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    private static final String URL = "jdbc:mariadb://localhost:3306/my_db";
    private static final String USER = "admin";
    private static final String PASSWORD = "admin";

    public static Connection getConnection() throws SQLException {
        Connection con = DriverManager.getConnection(URL, USER, PASSWORD);

        if (con != null) {
            //System.out.println("Conexión establecida correctamente.");
            return con;
        } else {
            //System.out.println("No se pudo establecer la conexión.");
            return null;
        }
    }
}
