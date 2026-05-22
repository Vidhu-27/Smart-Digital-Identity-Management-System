package database;

import models.User;
import utils.HashUtils;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public static boolean registerUser(String username, String password, String role) {
        // New registrations are PENDING until admin approves
        String sql = "INSERT INTO users(username, password, role, account_status) VALUES(?,?,?,'PENDING')";
        String hashedPassword = HashUtils.generateStringHash(password);
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            pstmt.setString(3, role);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }

    public static User loginUser(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        String hashedPassword = HashUtils.generateStringHash(password);
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, hashedPassword);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String status = rs.getString("account_status");
                // Block if not yet approved
                if ("PENDING".equals(status)) return null; // signals pending state to caller
                if ("SUSPENDED".equals(status)) return null;
                return buildUser(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Separate method to check if user exists but is pending (for UI messaging)
    public static String getAccountStatus(String username) {
        String sql = "SELECT account_status FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getString("account_status");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static User getUserById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return buildUser(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static List<User> getAllPendingUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE account_status = 'PENDING' AND role != 'ADMIN'";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(buildUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<User> getAllNonAdminUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role != 'ADMIN' ORDER BY id ASC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(buildUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<User> getAllActiveUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE role != 'ADMIN' ORDER BY trust_score DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(buildUser(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static boolean setAccountStatus(int userId, String status) {
        String sql = "UPDATE users SET account_status = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    public static boolean updateTrustScore(int userId, int delta) {
        String sql = "UPDATE users SET trust_score = trust_score + ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, delta);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    private static User buildUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("role"),
                rs.getInt("trust_score")
        );
    }
}
