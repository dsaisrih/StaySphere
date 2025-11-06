package services;

import db.DatabaseConnection;
import security.EncryptionUtil;

import java.sql.*;

/**
 * Service class for managing user-related operations such as registration,
 * authentication, and password management.
 * <p>
 * Automatically ensures the 'users' table exists when initialized.
 */
public class UserService {

    // Constructor → auto-creates table on initialization
    public UserService() {
        try {
            ensureUsersTableExists();
        } catch (Exception e) {
            System.err.println("[StaySphere] ❌ Failed to ensure 'users' table exists: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * ✅ Creates the 'users' table if it does not exist.
     * Uses consistent column naming and ENUM for role.
     */
    private void ensureUsersTableExists() {
        String sql = """
            CREATE TABLE IF NOT EXISTS users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                name VARCHAR(100) NOT NULL,
                email VARCHAR(100) NOT NULL UNIQUE,
                phone VARCHAR(15),
                password VARCHAR(255) NOT NULL,
                role ENUM('Customer', 'Admin', 'Manager') DEFAULT 'Customer',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
        """;

        try (Connection con = DatabaseConnection.getConnection();
             Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
            System.out.println("[StaySphere] ✅ Verified: 'users' table exists or was created successfully.");
        } catch (SQLException e) {
            throw new RuntimeException("[StaySphere] ❌ Error creating 'users' table: " + e.getMessage(), e);
        }
    }

    /**
     * ✅ Checks if a user exists by email and role (case-insensitive role match).
     *
     * @param email user's email
     * @param role  role of the user
     * @return true if user exists, false otherwise
     */
    public boolean userExists(String email, String role) {
        String normalizedRole = role.toLowerCase();
        String query = "SELECT 1 FROM users WHERE email = ? AND LOWER(role) = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, normalizedRole);

            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();

            System.out.println("[StaySphere] userExists check: email=" + email + ", role=" + role + ", found=" + exists);

            return exists;

        } catch (SQLException e) {
            System.err.println("[StaySphere] ❌ Error checking user existence: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ Verifies user's password by decrypting and comparing stored password.
     *
     * @param email    user's email
     * @param password raw password entered by user
     * @return true if password matches, false otherwise
     */
    public boolean verifyPassword(String email, String password) {
        String query = "SELECT password FROM users WHERE email = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String encrypted = rs.getString("password");
                String decrypted = EncryptionUtil.decrypt(encrypted);
                return password.equals(decrypted);
            }

            return false;

        } catch (Exception e) {
            System.err.println("[StaySphere] ❌ Error verifying password: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ Registers a new customer account.
     *
     * @param name     full name
     * @param email    email (unique)
     * @param phone    phone number
     * @param password raw password (will be encrypted)
     * @return true if registration successful, false if email already exists or failed
     */
    public boolean registerCustomer(String name, String email, String phone, String password) {
        String checkQuery = "SELECT user_id FROM users WHERE email = ?";
        String insertQuery = "INSERT INTO users (name, email, phone, password, role) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            // Check if email already registered
            try (PreparedStatement check = con.prepareStatement(checkQuery)) {
                check.setString(1, email);
                if (check.executeQuery().next()) {
                    System.err.println("[StaySphere] ⚠ Email already registered: " + email);
                    return false;
                }
            }

            // Encrypt and insert user data
            try (PreparedStatement ps = con.prepareStatement(insertQuery)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone);
                ps.setString(4, EncryptionUtil.encrypt(password));
                ps.setString(5, "Customer");
                return ps.executeUpdate() > 0;
            }

        } catch (Exception e) {
            System.err.println("[StaySphere] ❌ Error registering customer: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ Resets a user's password securely (encrypts new password).
     *
     * @param email       user's email
     * @param newPassword new plain-text password
     * @return true if updated successfully, false otherwise
     */
    public boolean resetPassword(String email, String newPassword) {
        String query = "UPDATE users SET password = ? WHERE email = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, EncryptionUtil.encrypt(newPassword));
            ps.setString(2, email);
            int updated = ps.executeUpdate();

            if (updated > 0) {
                System.out.println("[StaySphere] ✅ Password reset for: " + email);
                return true;
            } else {
                System.err.println("[StaySphere] ⚠ No user found with email: " + email);
                return false;
            }

        } catch (Exception e) {
            System.err.println("[StaySphere] ❌ Error resetting password: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}
