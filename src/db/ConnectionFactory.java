package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DATABASE = "reserva_db";
    private static final String USER = "root";
    private static final String PASSWORD = "Mljg01072001@";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false"
            + "&serverTimezone=America/Sao_Paulo"
            + "&allowPublicKeyRetrieval=true"
            + "&characterEncoding=UTF-8";

    /**
     * Retorna uma nova conexão com o banco de dados MySQL.
     *
     * @return Connection JDBC pronta para uso
     * @throws SQLException se não for possível estabelecer a conexão
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "Driver MySQL (com.mysql.cj.jdbc.Driver) não encontrado no ClassPath. "
                            + "Verifique se mysql-connector-j-9.x.x.jar está na pasta lib/.",
                    e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
