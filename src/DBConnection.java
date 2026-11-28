import java.sql.*;

public class DBConnection {
    // Sửa lại cho đúng máy của bạn (nếu dùng SQLEXPRESS: localhost\\SQLEXPRESS thay cho localhost:1433)
    static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=QLSinhVien;encrypt=true;trustServerCertificate=true";
    static final String USER = "sa";
    static final String PASS = "123456";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
