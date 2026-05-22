package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:db/identity_system.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {

            // Users table — now with account_status for admin approval
            String createUsersTable = "CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT UNIQUE NOT NULL," +
                    "password TEXT NOT NULL," +
                    "role TEXT NOT NULL," +
                    "trust_score INTEGER DEFAULT 0," +
                    "account_status TEXT DEFAULT 'PENDING'" +
                    ")";
            stmt.execute(createUsersTable);

            // Identities table — DigiLocker columns added
            String createIdentitiesTable = "CREATE TABLE IF NOT EXISTS identities (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "full_name TEXT NOT NULL," +
                    "dob TEXT NOT NULL," +
                    "address TEXT NOT NULL," +
                    "document_path TEXT," +
                    "document_hash TEXT," +
                    "verification_status TEXT DEFAULT 'PENDING'," +
                    "doc_name TEXT," +
                    "doc_expiry TEXT," +
                    "doc_category TEXT DEFAULT 'OTHER'," +
                    "doc_uid TEXT," +
                    "issued_by TEXT DEFAULT 'SELF'," +
                    "upload_type TEXT DEFAULT 'UPLOADED'," +
                    "FOREIGN KEY (user_id) REFERENCES users(id)" +
                    ")";
            stmt.execute(createIdentitiesTable);

            // Activity log — tracks every action in the system
            String createActivityLog = "CREATE TABLE IF NOT EXISTS activity_log (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER," +
                    "action TEXT," +
                    "doc_uid TEXT," +
                    "performed_by TEXT," +
                    "timestamp TEXT" +
                    ")";
            stmt.execute(createActivityLog);

            // Share tokens — time-limited document sharing
            String createShareTokens = "CREATE TABLE IF NOT EXISTS share_tokens (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "doc_uid TEXT," +
                    "token TEXT UNIQUE," +
                    "expiry TEXT," +
                    "used INTEGER DEFAULT 0" +
                    ")";
            stmt.execute(createShareTokens);

            // Migration: add risk columns to existing DB (safe — ignored if already present)
            try { stmt.execute("ALTER TABLE identities ADD COLUMN risk_score INTEGER DEFAULT 0"); } catch (SQLException ignored) {}
            try { stmt.execute("ALTER TABLE identities ADD COLUMN risk_flags TEXT DEFAULT ''"); } catch (SQLException ignored) {}

            // Seed admin — ACTIVE by default
            String insertAdmin = "INSERT OR IGNORE INTO users (username, password, role, trust_score, account_status) " +
                    "VALUES ('admin', '" + utils.HashUtils.generateStringHash("admin123") + "', 'ADMIN', 100, 'ACTIVE')";
            stmt.execute(insertAdmin);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
