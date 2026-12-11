package storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database configuration supporting MySQL JDBC connectivity
 * as outlined in the project synopsis.
 */
public class DatabaseConfig {
    private static String url = "jdbc:mysql://localhost:3306/alumni_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static String user = "root";
    private static String password = "";

    public static void configure(String dbUrl, String dbUser, String dbPassword) {
        url = dbUrl;
        user = dbUser;
        password = dbPassword;
    }

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Driver may not be on classpath; will throw SQLException if DriverManager can't find it
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean isAvailable() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (Throwable t) {
            return false;
        }
    }
}

