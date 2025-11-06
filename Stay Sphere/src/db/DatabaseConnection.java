package db;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {

    private static final Properties props = new Properties();

    // Prevent instantiation
    private DatabaseConnection() {}

    static {
        // ✅ Load properties from resources/db.properties
        try (InputStream is = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (is != null) {
                props.load(is);
                System.out.println("[StaySphere] ✅ Loaded database configuration from db.properties");
            } else {
                System.err.println("[StaySphere] ⚠ db.properties not found. Using default connection settings.");
            }
        } catch (Exception e) {
            System.err.println("[StaySphere] ⚠ Error loading db.properties: " + e.getMessage());
        }

        // ✅ Load MySQL driver (once)
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("[StaySphere] ❌ MySQL Driver not found. Add mysql-connector-j to lib/ or classpath.", e);
        }

        // ✅ Automatically ensure the users table exists
        createUsersTableIfNotExists();
    }

    public static Connection getConnection() throws SQLException {
        // ✅ Fallback defaults
        String url = props.getProperty("db.url", "jdbc:mysql://127.0.0.1:3306/staysphere?useSSL=false&serverTimezone=UTC");
        String user = props.getProperty("db.user", "root");
        String pass = props.getProperty("db.password", "D$ai1919");

        return DriverManager.getConnection(url, user, pass);
    }

    /**
     * ✅ Create the users table if it does not exist.
     */
    private static void createUsersTableIfNotExists() {
        String createTableSQL = """
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                password VARCHAR(255) NOT NULL,
                role VARCHAR(50) DEFAULT 'Customer',
                phone VARCHAR(15),
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
        """;

        try (Connection con = getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate(createTableSQL);
            System.out.println("[StaySphere] ✅ Verified 'users' table exists.");
        } catch (SQLException e) {
            System.err.println("[StaySphere] ❌ Failed to verify/create 'users' table: " + e.getMessage());
        }
    }

    /**
     * 🧪 Utility method to quickly test database connectivity.
     * Can be used from main() or startup diagnostics.
     */
    public static boolean testConnection() {
        try (Connection con = getConnection()) {
            if (con != null && !con.isClosed()) {
                System.out.println("[StaySphere] ✅ Database connection successful!");
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[StaySphere] ❌ Database connection failed: " + e.getMessage());
        }
        return false;
    }

    // For quick manual test
    public static void main(String[] args) {
        if (testConnection()) {
            createUsersTableIfNotExists();
        }
    }
}
