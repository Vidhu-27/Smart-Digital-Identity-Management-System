package database;

import models.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * RiskEngine — Weighted Rule-Based Anomaly Detection System
 *
 * Formula: RiskScore = Σ (w_i * 1[rule_i triggered])
 *
 * Rules and Weights:
 *   DUPLICATE_HASH       w=40  — same file hash already in DB
 *   EXPIRED_ON_SUBMIT    w=30  — expiry date already past
 *   RAPID_FIRE           w=25  — 3+ submissions by same user in 60s
 *   NEGATIVE_TRUST       w=20  — user trust score < 0
 *   CATEGORY_MISMATCH    w=15  — doc type inconsistent with category
 *
 * Score → Tier:
 *   0        = CLEAN
 *   1–30     = LOW RISK
 *   31–60    = MEDIUM RISK
 *   61–100   = HIGH RISK
 */
public class RiskEngine {

    // ── Rule weights ──────────────────────────────────────────
    private static final int W_DUPLICATE_HASH    = 40;
    private static final int W_EXPIRED_ON_SUBMIT = 30;
    private static final int W_RAPID_FIRE        = 25;
    private static final int W_NEGATIVE_TRUST    = 20;
    private static final int W_CATEGORY_MISMATCH = 15;

    // ── Forbidden doc keywords per category ──────────────────
    private static final Map<String, List<String>> CATEGORY_FORBIDDEN = new HashMap<>();
    static {
        CATEGORY_FORBIDDEN.put("HEALTH",     Arrays.asList("License", "Passport", "ITR", "Marksheet", "Degree", "PAN", "Aadhaar"));
        CATEGORY_FORBIDDEN.put("FINANCIAL",  Arrays.asList("Vaccination", "Driving", "Marksheet", "Degree", "Medical"));
        CATEGORY_FORBIDDEN.put("EDUCATION",  Arrays.asList("ITR", "Vaccination", "Driving", "Medical", "Bank Statement"));
        CATEGORY_FORBIDDEN.put("TRANSPORT",  Arrays.asList("Vaccination", "ITR", "Marksheet", "Degree", "Medical"));
        CATEGORY_FORBIDDEN.put("IDENTITY",   Arrays.asList("ITR", "Vaccination", "Marksheet", "Degree", "Bank Statement", "Salary"));
    }

    // ─────────────────────────────────────────────────────────
    public static RiskResult evaluate(int userId, String docHash,
                                      String docExpiry, String docCategory, String docName) {
        int score = 0;
        List<Flag> flags = new ArrayList<>();

        // Rule 1 ── DUPLICATE_HASH
        if (docHash != null && IdentityDAO.hashExists(docHash)) {
            score += W_DUPLICATE_HASH;
            flags.add(new Flag("DUPLICATE_HASH",
                    "This exact file has been submitted before. Identical document fingerprint (SHA-256) detected in the system.",
                    W_DUPLICATE_HASH));
        }

        // Rule 2 ── EXPIRED_ON_SUBMIT
        try {
            LocalDate expiry = LocalDate.parse(docExpiry);
            if (expiry.isBefore(LocalDate.now())) {
                long daysExpired = java.time.temporal.ChronoUnit.DAYS.between(expiry, LocalDate.now());
                score += W_EXPIRED_ON_SUBMIT;
                flags.add(new Flag("EXPIRED_ON_SUBMIT",
                        "Document expiry date (" + docExpiry + ") is " + daysExpired + " day(s) in the past at time of submission.",
                        W_EXPIRED_ON_SUBMIT));
            }
        } catch (Exception ignored) {}

        // Rule 3 ── RAPID_FIRE_SUBMISSION
        int recentCount = IdentityDAO.recentSubmissionCount(userId, 60);
        if (recentCount >= 2) {
            score += W_RAPID_FIRE;
            flags.add(new Flag("RAPID_FIRE_SUBMISSION",
                    "User has made " + (recentCount + 1) + " submissions within the last 60 seconds. Possible automated behaviour.",
                    W_RAPID_FIRE));
        }

        // Rule 4 ── NEGATIVE_TRUST_HISTORY
        User u = UserDAO.getUserById(userId);
        if (u != null && u.getTrustScore() < 0) {
            score += W_NEGATIVE_TRUST;
            flags.add(new Flag("NEGATIVE_TRUST_HISTORY",
                    "User's Global Trust Score is " + u.getTrustScore() + " (negative). Prior tamper or rejection events on record.",
                    W_NEGATIVE_TRUST));
        }

        // Rule 5 ── CATEGORY_TYPE_MISMATCH
        if (docCategory != null && docName != null) {
            List<String> forbidden = CATEGORY_FORBIDDEN.getOrDefault(docCategory, Collections.emptyList());
            for (String keyword : forbidden) {
                if (docName.contains(keyword)) {
                    score += W_CATEGORY_MISMATCH;
                    flags.add(new Flag("CATEGORY_MISMATCH",
                            "Document \"" + docName + "\" does not belong in category " + docCategory +
                            ". Keyword \"" + keyword + "\" is inconsistent with this category.",
                            W_CATEGORY_MISMATCH));
                    break;
                }
            }
        }

        return new RiskResult(Math.min(score, 100), flags);
    }

    // ── Risk tier label ──────────────────────────────────────
    public static String getTier(int score) {
        if (score == 0)       return "CLEAN";
        if (score <= 30)      return "LOW RISK";
        if (score <= 60)      return "MEDIUM RISK";
        return "HIGH RISK";
    }

    // ── Inner classes ────────────────────────────────────────
    public static class Flag {
        public final String code;
        public final String description;
        public final int weight;

        public Flag(String code, String description, int weight) {
            this.code = code;
            this.description = description;
            this.weight = weight;
        }
    }

    public static class RiskResult {
        public final int score;
        public final List<Flag> flags;

        public RiskResult(int score, List<Flag> flags) {
            this.score = score;
            this.flags = flags;
        }

        public String flagsAsString() {
            if (flags.isEmpty()) return "";
            StringBuilder sb = new StringBuilder();
            for (Flag f : flags) sb.append(f.code).append("|");
            return sb.toString();
        }

        public boolean isCritical() { return score >= 61; }
    }
}
