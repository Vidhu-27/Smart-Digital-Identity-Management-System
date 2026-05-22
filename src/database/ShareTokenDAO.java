package database;

import models.Identity;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class ShareTokenDAO {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String createShareToken(String docUid) {
        String token = UUID.randomUUID().toString().replace("-", "").substring(0, 10).toUpperCase();
        String expiry = LocalDateTime.now().plusHours(24).format(FMT);
        String sql = "INSERT INTO share_tokens(doc_uid, token, expiry, used) VALUES(?,?,?,0)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, docUid);
            pstmt.setString(2, token);
            pstmt.setString(3, expiry);
            pstmt.executeUpdate();
            return token;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Identity verifyToken(String token) {
        String sql = "SELECT * FROM share_tokens WHERE token = ? AND used = 0";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, token.trim().toUpperCase());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String expiry = rs.getString("expiry");
                LocalDateTime expiryTime = LocalDateTime.parse(expiry, FMT);
                if (LocalDateTime.now().isAfter(expiryTime)) {
                    return null; // expired
                }
                String docUid = rs.getString("doc_uid");
                return IdentityDAO.getByDocUid(docUid);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
