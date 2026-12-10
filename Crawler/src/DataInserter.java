import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

public class DataInserter {
    public static void insertData(String nombre, String marca, double cantidad, String unidad_medida,
                                  String detalles, Map<String, Double> mapa) throws SQLException {
        long idProducto = -1;

        String sql = "INSERT INTO producto (nombre, marca, cantidad, unidad_medida, detalles) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnector.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, nombre);
            statement.setString(2, marca);
            statement.setDouble(3, cantidad);
            statement.setString(4, unidad_medida);
            statement.setString(5, detalles);

            int filasAfectadas = statement.executeUpdate();

            if (filasAfectadas > 0) {
                // Obtener las claves generadas (en este caso, solo estamos interesados en la columna ID)
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        idProducto = generatedKeys.getLong(1);
                        System.out.println("Se ha insertado una fila con ID generado: " + idProducto);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        if(idProducto != -1){
            for(Map.Entry<String, Double> par: mapa.entrySet()){ //Mapa<Supermercado, Precio>
            //for(String par: mapa.keySet()){
                int idSupermercado = -1;

                // Consulta SQL para obtener el ID del supermercado
                sql = "SELECT id FROM supermercado WHERE nombre = ?";
                
                try (Connection connection = DatabaseConnector.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
                    
                    statement.setString(1, par.getKey());
                    ResultSet resultado = statement.executeQuery();

                    // Verificar si se encontró el supermercado
                    if (resultado.next()) {
                        idSupermercado = resultado.getInt("id");
                        //System.out.println("ID del supermercado " + par.getKey() + ": " + idSupermercado);
                    } else {
                        System.out.println("Supermercado no encontrado: " + par.getKey());
                    }
                }
                if(idSupermercado != -1){
                    sql = "INSERT INTO producto_supermercado (producto, supermercado, precio) " +
                        "VALUES (?, ?, ?)";

                    try (Connection connection = DatabaseConnector.getConnection();
                        PreparedStatement statement = connection.prepareStatement(sql)) {
                        statement.setLong(1, idProducto);
                        statement.setInt(2, idSupermercado);
                        statement.setDouble(3, par.getValue());

                        statement.executeUpdate();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }
}
