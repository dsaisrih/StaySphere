package src;

import ui.StaySphereIntro;
import ui.LoginPage;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Main entry point for StaySphere Application
 */
public class Main {

    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/staysphere?useSSL=false";
    private static final String USER = "root";        // 🔹 your MySQL username
    private static final String PASSWORD = "D$ai1919"; // 🔹 your MySQL password

    public static void main(String[] args) {
        // Set native look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        // Load MySQL JDBC driver before starting UI
        if (loadJDBCDriver() && testDatabaseConnection()) {
            // Run splash and login UI
            SwingUtilities.invokeLater(Main::showSplashAndLaunch);
        } else {
            JOptionPane.showMessageDialog(null,
                    "❌ Database connection failed.\nPlease check your MySQL server and credentials.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Loads the MySQL JDBC driver class.
     */
    private static boolean loadJDBCDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL JDBC Driver loaded successfully!");
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Failed to load MySQL JDBC Driver!");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Tests the database connection.
     */
    private static boolean testDatabaseConnection() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            System.out.println("✅ Connected to StaySphere Database!");
            return true;
        } catch (SQLException e) {
            System.err.println("❌ Database Connection Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Shows the splash screen, then opens the login page.
     */
    private static void showSplashAndLaunch() {
        StaySphereIntro splash = new StaySphereIntro();
        splash.setVisible(true);

        int splashDuration = 3000; // 3 seconds
        try {
            Thread.sleep(splashDuration);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        splash.dispose();

        LoginPage loginPage = new LoginPage();
        loginPage.setVisible(true);
        loginPage.setLocationRelativeTo(null);
    }
}
