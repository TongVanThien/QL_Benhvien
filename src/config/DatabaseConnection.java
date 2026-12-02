package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL = "jdbc:sqlserver://localhost:1433;"
                                    + "databaseName=HospitalManagement;"
                                    + "encrypt=true;"
                                    + "trustServerCertificate=true;";
    private static final String USER = "hms_user";
    private static final String PASS = "123456"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Hàm main dùng để test kết nối
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("KET NOI SQL SERVER THANH CONG!");
            }
        } catch (SQLException e) {
            System.out.println("KET NOI THAT BAI!");
            e.printStackTrace();
        }
    }
}