package database;

import models.Identity;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class IdentityDAO {

    public static boolean applyForIdentity(int userId, String fullName, String dob, String address,
                                            String docPath, String hash, String docName, String docExpiry,
                                            String docCategory, String uploadType, String issuedBy,
                                            int riskScore, String riskFlags) {
        String docUid = "DOC-" + userId + "-" + System.currentTimeMillis();
        String sql = "INSERT INTO identities(user_id, full_name, dob, address, document_path, document_hash, " +
                     "doc_name, doc_expiry, doc_category, doc_uid, issued_by, upload_type, " +
                     "verification_status, risk_score, risk_flags) " +
                     "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,'PENDING',?,?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, fullName);
            pstmt.setString(3, dob);
            pstmt.setString(4, address);
            pstmt.setString(5, docPath);
            pstmt.setString(6, hash);
            pstmt.setString(7, docName);
            pstmt.setString(8, docExpiry);
            pstmt.setString(9, docCategory);
            pstmt.setString(10, docUid);
            pstmt.setString(11, issuedBy);
            pstmt.setString(12, uploadType);
            pstmt.setInt(13, riskScore);
            pstmt.setString(14, riskFlags);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // Admin pushes an issued document directly to a user (auto-approved, no risk)
    public static boolean issueDocumentToUser(int userId, String fullName, String dob, String address,
                                               String docName, String docExpiry, String docCategory, String issuedByAdmin) {
        String docUid = "ISS-" + userId + "-" + System.currentTimeMillis();
        String sql = "INSERT INTO identities(user_id, full_name, dob, address, document_path, document_hash, " +
                     "doc_name, doc_expiry, doc_category, doc_uid, issued_by, upload_type, " +
                     "verification_status, risk_score, risk_flags) " +
                     "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,'APPROVED',0,'')";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, fullName);
            pstmt.setString(3, dob);
            pstmt.setString(4, address);
            pstmt.setString(5, "ISSUED_DIRECT");
            pstmt.setString(6, "N/A");
            pstmt.setString(7, docName);
            pstmt.setString(8, docExpiry);
            pstmt.setString(9, docCategory);
            pstmt.setString(10, docUid);
            pstmt.setString(11, issuedByAdmin);
            pstmt.setString(12, "ISSUED");
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    // ── Risk Engine helpers ──────────────────────────────────

    /** Returns true if this exact document hash is already in the system */
    public static boolean hashExists(String hash) {
        String sql = "SELECT COUNT(*) FROM identities WHERE document_hash = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, hash);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    /** Returns count of submissions by this user in the last N seconds */
    public static int recentSubmissionCount(int userId, int withinSeconds) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String cutoff = LocalDateTime.now().minusSeconds(withinSeconds).format(fmt);
        // We approximate using activity_log LOGIN timestamps — check actual identity count
        String sql = "SELECT COUNT(*) FROM identities WHERE user_id = ? AND rowid > " +
                     "(SELECT COALESCE(MAX(rowid),0) FROM identities WHERE user_id = ?)";
        // Simpler: count rows created very recently using auto-increment proximity
        // Use activity_log for UPLOAD actions within window
        String sql2 = "SELECT COUNT(*) FROM activity_log WHERE user_id = ? AND action = 'UPLOAD' AND timestamp >= ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql2)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, cutoff);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // ── Row mapping ──────────────────────────────────────────

    private static Identity mapRow(ResultSet rs) throws SQLException {
        Identity id = new Identity(
                rs.getInt("id"),
                rs.getInt("user_id"),
                rs.getString("full_name"),
                rs.getString("dob"),
                rs.getString("address"),
                rs.getString("document_path"),
                rs.getString("document_hash"),
                rs.getString("verification_status"),
                rs.getString("doc_name"),
                rs.getString("doc_expiry"),
                rs.getString("doc_category"),
                rs.getString("doc_uid"),
                rs.getString("issued_by"),
                rs.getString("upload_type")
        );
        try {
            id.setRiskScore(rs.getInt("risk_score"));
            id.setRiskFlags(rs.getString("risk_flags"));
        } catch (SQLException ignored) {} // graceful if columns missing in old DB
        return id;
    }

    // ── Standard queries ─────────────────────────────────────

    public static Identity getIdentityByUser(int userId) {
        String sql = "SELECT * FROM identities WHERE user_id = ? ORDER BY id DESC LIMIT 1";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static Identity getByDocUid(String docUid) {
        String sql = "SELECT * FROM identities WHERE doc_uid = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, docUid);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public static List<Identity> getAllIdentitiesByUser(int userId) {
        List<Identity> list = new ArrayList<>();
        String sql = "SELECT * FROM identities WHERE user_id = ? ORDER BY id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Identity> getAllIdentitiesByUserAndCategory(int userId, String category) {
        List<Identity> list = new ArrayList<>();
        String sql = "SELECT * FROM identities WHERE user_id = ? AND doc_category = ? ORDER BY id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            pstmt.setString(2, category);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Identity> getAllPending() {
        List<Identity> list = new ArrayList<>();
        String sql = "SELECT * FROM identities WHERE verification_status = 'PENDING' ORDER BY risk_score DESC, id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static List<Identity> getAllIdentities() {
        List<Identity> list = new ArrayList<>();
        String sql = "SELECT * FROM identities ORDER BY id DESC";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public static boolean updateStatus(int identityId, String status) {
        String sql = "UPDATE identities SET verification_status = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, identityId);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}
