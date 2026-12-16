import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    private static final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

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
