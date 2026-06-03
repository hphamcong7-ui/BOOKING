package database;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectDB {
    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "1433";
    private static final String DEFAULT_DB_NAME = "QuanLyThueNha";

    private static String buildJdbcUrl() {
        String host = System.getenv().getOrDefault("DB_HOST", DEFAULT_HOST);
        String port = System.getenv().getOrDefault("DB_PORT", DEFAULT_PORT);
        String db = System.getenv().getOrDefault("DB_NAME", DEFAULT_DB_NAME);
        return "jdbc:sqlserver://" + host + ":" + port + ";databaseName=" + db + ";encrypt=true;trustServerCertificate=true;";
    }
    static {
        try {
            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            System.err.println("Lỗi: Không tìm thấy Driver SQL Server!");
            e.printStackTrace();
        }
    }

public static Connection getConnection() throws SQLException {
    String url = buildJdbcUrl();
    String user = System.getenv().getOrDefault("DB_USER", "sa");
    String pass = System.getenv().getOrDefault("DB_PASS", "conghung123");

    System.out.println(">> Đang mở kết nối đến CSDL...");
    Connection conn = DriverManager.getConnection(url, user, pass);
    System.out.println(">> Kết nối thành công!");
    return conn;
    }
}
