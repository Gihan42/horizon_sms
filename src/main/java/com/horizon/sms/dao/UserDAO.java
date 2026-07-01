package com.horizon.sms.dao;

import com.horizon.sms.config.DatabaseConnection;
import com.horizon.sms.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    /**
     * Authenticates a user using username and raw password.
     * Uses BCrypt to verify the password hash.
     * @return User object if successful, null otherwise.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT id, username, password_hash, role, associated_id FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String passwordHash = rs.getString("password_hash");
                    // Verify password hash using BCrypt
                    if (BCrypt.checkpw(password, passwordHash)) {
                        User user = new User();
                        user.setId(rs.getInt("id"));
                        user.setUsername(rs.getString("username"));
                        user.setPasswordHash(passwordHash);
                        user.setRole(rs.getString("role"));
                        user.setAssociatedId(rs.getString("associated_id"));
                        return user;
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during authentication query.");
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Creates a new user in the database with a BCrypt hashed password.
     * @return true if successful, false otherwise.
     */
    public boolean createUser(String username, String rawPassword, String role, String associatedId) {
        String sql = "INSERT INTO users (username, password_hash, role, associated_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, BCrypt.hashpw(rawPassword, BCrypt.gensalt(10)));
            pstmt.setString(3, role);
            if (associatedId != null) {
                pstmt.setString(4, associatedId);
            } else {
                pstmt.setNull(4, java.sql.Types.VARCHAR);
            }
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error creating user.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Retrieves all user records.
     */
    public java.util.List<User> getAllUsers() {
        java.util.List<User> users = new java.util.ArrayList<>();
        String sql = "SELECT id, username, password_hash, role, associated_id FROM users ORDER BY id ASC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPasswordHash(rs.getString("password_hash"));
                u.setRole(rs.getString("role"));
                u.setAssociatedId(rs.getString("associated_id"));
                users.add(u);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving users.");
            e.printStackTrace();
        }
        return users;
    }

    /**
     * Updates an existing user record.
     */
    public boolean updateUser(User user, String newPassword) {
        String sql;
        boolean changePassword = (newPassword != null && !newPassword.trim().isEmpty());
        if (changePassword) {
            sql = "UPDATE users SET username = ?, password_hash = ?, role = ?, associated_id = ? WHERE id = ?";
        } else {
            sql = "UPDATE users SET username = ?, role = ?, associated_id = ? WHERE id = ?";
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, user.getUsername());
            if (changePassword) {
                pstmt.setString(2, BCrypt.hashpw(newPassword, BCrypt.gensalt(10)));
                pstmt.setString(3, user.getRole());
                if (user.getAssociatedId() != null) {
                    pstmt.setString(4, user.getAssociatedId());
                } else {
                    pstmt.setNull(4, java.sql.Types.VARCHAR);
                }
                pstmt.setInt(5, user.getId());
            } else {
                pstmt.setString(2, user.getRole());
                if (user.getAssociatedId() != null) {
                    pstmt.setString(3, user.getAssociatedId());
                } else {
                    pstmt.setNull(3, java.sql.Types.VARCHAR);
                }
                pstmt.setInt(4, user.getId());
            }

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user.");
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Deletes a user record by ID.
     */
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting user.");
            e.printStackTrace();
            return false;
        }
    }
}
