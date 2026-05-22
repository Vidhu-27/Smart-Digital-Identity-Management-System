package ui;

import database.*;
import models.Identity;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class AdminDashboard extends JFrame {
    private JTable pendingTable, historyTable, userPendingTable;
    private DefaultTableModel pendingModel, historyModel, userPendingModel;
    private List<Identity> pendingList, historyList;
    private List<User> pendingUserList;

    public AdminDashboard() {
        setTitle("SecureVault — Admin Control Node");
        setSize(1060, 620);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadAllData();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(20, 30, 20, 30));
        setContentPane(mainPanel);

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Admin Control Node");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        JButton btnLogout = new JButton("Secure Logout");
        btnLogout.setFocusPainted(false);
        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // ── Tab 1: Active Queue ──
        JPanel queuePanel = new JPanel(new BorderLayout(10, 10));
        pendingModel = makeDocModel(false);
        pendingTable = makeTable(pendingModel, true);
        queuePanel.add(new JScrollPane(pendingTable), BorderLayout.CENTER);

        JPanel qBtns = new JPanel(new GridLayout(1, 4, 12, 0));
        JButton btnApprove    = makeBtn("Approve",        new Color(46, 204, 113));
        JButton btnReject     = makeBtn("Reject",         new Color(231, 76, 60));
        JButton btnOpenDoc    = makeBtn("Open Document",  new Color(52, 152, 219));
        JButton btnRiskDetail = makeBtn("Risk Breakdown", new Color(155, 89, 182));
        qBtns.add(btnApprove); qBtns.add(btnReject); qBtns.add(btnOpenDoc); qBtns.add(btnRiskDetail);
        queuePanel.add(qBtns, BorderLayout.SOUTH);
        tabs.addTab("Active Queue", queuePanel);

        // ── Tab 2: Global History Ledger ──
        JPanel historyPanel = new JPanel(new BorderLayout(10, 10));
        historyModel = makeDocModel(true);
        historyTable = makeTable(historyModel, false);
        historyPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        JPanel hBtns = new JPanel(new GridLayout(1, 3, 12, 0));
        JButton btnAdjustTrust = makeBtn("Manual Trust Adjustment", new Color(155, 89, 182));
        JButton btnOpenDocH    = makeBtn("Open Document Natively",  new Color(52, 152, 219));
        JButton btnVerifyToken = makeBtn("Verify Share Token",       new Color(230, 126, 34));
        hBtns.add(btnAdjustTrust); hBtns.add(btnOpenDocH); hBtns.add(btnVerifyToken);
        historyPanel.add(hBtns, BorderLayout.SOUTH);
        tabs.addTab("Global Ledger", historyPanel);

        // ── Tab 3: User Accounts ──
        JPanel registPanel = new JPanel(new BorderLayout(10, 10));
        userPendingModel = new DefaultTableModel(
                new String[]{"User ID", "Username", "Role", "Trust Score", "Account Status"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        userPendingTable = makeTable(userPendingModel, false);
        registPanel.add(new JScrollPane(userPendingTable), BorderLayout.CENTER);

        JPanel rBtns = new JPanel(new GridLayout(1, 3, 12, 0));
        JButton btnActivate = makeBtn("Activate Account",       new Color(46, 204, 113));
        JButton btnSuspend  = makeBtn("Suspend Account",        new Color(231, 76, 60));
        JButton btnIssueDoc = makeBtn("Issue Document to User", new Color(142, 68, 173));
        rBtns.add(btnActivate); rBtns.add(btnSuspend); rBtns.add(btnIssueDoc);
        registPanel.add(rBtns, BorderLayout.SOUTH);
        tabs.addTab("User Accounts", registPanel);

        mainPanel.add(tabs, BorderLayout.CENTER);

        // ── Action Listeners ──
        btnApprove.addActionListener(e -> processQueueAction("APPROVED"));
        btnReject.addActionListener(e -> processQueueAction("REJECTED"));
        btnOpenDoc.addActionListener(e -> openDoc(pendingTable, pendingList));
        btnRiskDetail.addActionListener(e -> showRiskBreakdown());
        btnAdjustTrust.addActionListener(e -> modifyTrustScore());
        btnOpenDocH.addActionListener(e -> openDoc(historyTable, historyList));
        btnVerifyToken.addActionListener(e -> verifyShareToken());
        btnActivate.addActionListener(e -> setUserAccountStatus("ACTIVE"));
        btnSuspend.addActionListener(e -> setUserAccountStatus("SUSPENDED"));
        btnIssueDoc.addActionListener(e -> issueDocumentToUser());
        btnLogout.addActionListener(e -> {
            utils.Session.logout();
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }

    // ── UI Helpers ────────────────────────────────────────────────────────────

    private DefaultTableModel makeDocModel(boolean isHistory) {
        String[] cols = isHistory
                ? new String[]{"ID", "User", "Applicant", "Category", "Document", "Expiry", "Status"}
                : new String[]{"ID", "User", "Applicant", "Category", "Document", "Expiry", "Risk Score", "Risk Tier"};
        return new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable makeTable(DefaultTableModel model, boolean isQueue) {
        JTable t = new JTable(model);
        t.setRowHeight(34);
        t.setShowGrid(false);
        t.setFillsViewportHeight(true);
        t.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.getTableHeader().setPreferredSize(new Dimension(100, 38));
        if (isQueue) {
            // Color-code the Risk Tier column (col 7)
            t.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(JTable tbl, Object val, boolean selected,
                        boolean focused, int row, int col) {
                    super.getTableCellRendererComponent(tbl, val, selected, focused, row, col);
                    setHorizontalAlignment(CENTER);
                    if (!selected && col == 7) {
                        Object tierObj = model.getValueAt(row, 7);
                        String tier = tierObj != null ? tierObj.toString() : "";
                        if ("HIGH RISK".equals(tier))        setForeground(new Color(231, 76, 60));
                        else if ("MEDIUM RISK".equals(tier)) setForeground(new Color(243, 156, 18));
                        else if ("LOW RISK".equals(tier))    setForeground(new Color(241, 196, 15));
                        else                                  setForeground(new Color(46, 204, 113));
                    } else if (!selected) {
                        setForeground(tbl.getForeground());
                    }
                    return this;
                }
            });
        } else {
            javax.swing.table.DefaultTableCellRenderer cr = new javax.swing.table.DefaultTableCellRenderer();
            cr.setHorizontalAlignment(JLabel.CENTER);
            t.setDefaultRenderer(Object.class, cr);
        }
        return t;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(150, 42));
        return b;
    }

    // ── Data Loading ──────────────────────────────────────────────────────────

    private void loadAllData() {
        pendingModel.setRowCount(0);
        historyModel.setRowCount(0);
        userPendingModel.setRowCount(0);

        // Pending queue — ordered by risk_score DESC in DAO
        pendingList = IdentityDAO.getAllPending();
        for (Identity id : pendingList) {
            int rs = id.getRiskScore();
            pendingModel.addRow(new Object[]{
                id.getId(), id.getUserId(), id.getFullName(),
                id.getDocCategory(), id.getDocName(), id.getDocExpiry(),
                rs, RiskEngine.getTier(rs)
            });
        }

        historyList = IdentityDAO.getAllIdentities();
        for (Identity id : historyList) {
            historyModel.addRow(new Object[]{
                id.getId(), id.getUserId(), id.getFullName(),
                id.getDocCategory(), id.getDocName(), id.getDocExpiry(),
                id.getVerificationStatus()
            });
        }

        pendingUserList = UserDAO.getAllNonAdminUsers();
        for (User u : pendingUserList) {
            String status = UserDAO.getAccountStatus(u.getUsername());
            userPendingModel.addRow(new Object[]{
                u.getId(), u.getUsername(), u.getRole(), u.getTrustScore(),
                status != null ? status : "ACTIVE"
            });
        }
    }

    // ── Actions ───────────────────────────────────────────────────────────────

    private void processQueueAction(String status) {
        int row = pendingTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a pending document first."); return; }
        Identity sel = pendingList.get(row);
        VerificationService.VerificationResult result = VerificationService.processVerification(sel, status);
        if (result.success) {
            if ("TAMPERED".equals(result.statusApplied)) {
                JOptionPane.showMessageDialog(this,
                        "SECURITY ALERT: Document hash mismatch! Marked as TAMPERED.",
                        "Tamper Detected", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Status updated to: " + result.statusApplied);
            }
            loadAllData();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating status.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showRiskBreakdown() {
        int row = pendingTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a document from the Active Queue first."); return; }
        Identity sel = pendingList.get(row);
        int score = sel.getRiskScore();

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel header = new JLabel("Risk Analysis — " + sel.getDocName() + "  (User #" + sel.getUserId() + ")");
        header.setFont(new Font("Segoe UI", Font.BOLD, 15));
        panel.add(header);
        panel.add(Box.createVerticalStrut(8));

        Color tierColor = score >= 61 ? new Color(231, 76, 60)
                        : score >= 31 ? new Color(243, 156, 18)
                        : score >= 1  ? new Color(241, 196, 15)
                        :               new Color(46, 204, 113);
        JLabel scoreLabel = new JLabel("Score: " + score + " / 100   [" + RiskEngine.getTier(score) + "]");
        scoreLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        scoreLabel.setForeground(tierColor);
        panel.add(scoreLabel);
        panel.add(Box.createVerticalStrut(12));

        // Re-evaluate to get full flag descriptions
        RiskEngine.RiskResult result = RiskEngine.evaluate(
                sel.getUserId(), sel.getDocumentHash(),
                sel.getDocExpiry(), sel.getDocCategory(), sel.getDocName());

        if (result.flags.isEmpty()) {
            panel.add(new JLabel("No anomaly flags — document appears legitimate."));
        } else {
            for (RiskEngine.Flag f : result.flags) {
                JPanel flagPanel = new JPanel(new GridLayout(2, 1, 2, 2));
                flagPanel.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(90, 60, 10), 1),
                        new EmptyBorder(6, 10, 6, 10)));
                JLabel code = new JLabel("!! " + f.code + "   [weight: +" + f.weight + "]");
                code.setFont(new Font("Segoe UI", Font.BOLD, 12));
                code.setForeground(new Color(243, 156, 18));
                JLabel desc = new JLabel("<html><small>" + f.description + "</small></html>");
                desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                flagPanel.add(code);
                flagPanel.add(desc);
                panel.add(flagPanel);
                panel.add(Box.createVerticalStrut(6));
            }
        }

        JOptionPane.showMessageDialog(this, panel, "Risk Breakdown", JOptionPane.WARNING_MESSAGE);
    }

    private void openDoc(JTable table, List<Identity> list) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a row first."); return; }
        try {
            String path = list.get(row).getDocumentPath();
            if ("ISSUED_DIRECT".equals(path)) {
                JOptionPane.showMessageDialog(this,
                        "This document was issued directly — no physical file.", "Issued Document",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            File file = new File(path);
            if (!file.exists()) {
                JOptionPane.showMessageDialog(this, "File missing from vault.", "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot open file: " + ex.getMessage());
        }
    }

    private void modifyTrustScore() {
        int row = historyTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an identity from the History Ledger."); return; }
        String input = JOptionPane.showInputDialog(this, "Enter Trust Score Offset (e.g. 20 or -10):", "0");
        if (input != null && !input.trim().isEmpty()) {
            try {
                int delta = Integer.parseInt(input.trim());
                int uid = historyList.get(row).getUserId();
                UserDAO.updateTrustScore(uid, delta);
                ActivityLogDAO.logAction(uid, "TRUST_OVERRIDE", "+" + delta, "admin");
                JOptionPane.showMessageDialog(this, "Trust score adjusted by " + delta + ".");
                loadAllData();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Invalid number.");
            }
        }
    }

    private void verifyShareToken() {
        String token = JOptionPane.showInputDialog(this, "Enter Share Token:");
        if (token == null || token.trim().isEmpty()) return;
        Identity doc = ShareTokenDAO.verifyToken(token);
        if (doc == null) {
            JOptionPane.showMessageDialog(this,
                    "Token is invalid or has expired.", "Verification Failed", JOptionPane.ERROR_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this,
                    "Token Valid!\n\nDocument: " + doc.getDocName() +
                    "\nCategory: " + doc.getDocCategory() +
                    "\nHolder: " + doc.getFullName() +
                    "\nStatus: " + doc.getVerificationStatus() +
                    "\nExpiry: " + doc.getDocExpiry() +
                    "\nUID: " + doc.getDocUid(),
                    "Document Verified", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void setUserAccountStatus(String newStatus) {
        int row = userPendingTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        User sel = pendingUserList.get(row);
        UserDAO.setAccountStatus(sel.getId(), newStatus);
        ActivityLogDAO.logAction(sel.getId(),
                "ACTIVE".equals(newStatus) ? "ACCOUNT_ACTIVATED" : "ACCOUNT_SUSPENDED", "-", "admin");
        JOptionPane.showMessageDialog(this, "User '" + sel.getUsername() + "' is now " + newStatus + ".");
        loadAllData();
    }

    private void issueDocumentToUser() {
        int row = userPendingTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a user from the list first."); return; }
        User sel = pendingUserList.get(row);

        String[] categories = {"IDENTITY", "EDUCATION", "TRANSPORT", "HEALTH", "FINANCIAL"};
        String category = (String) JOptionPane.showInputDialog(this, "Select Document Category:",
                "Issue Document", JOptionPane.PLAIN_MESSAGE, null, categories, "IDENTITY");
        if (category == null) return;

        String docName = JOptionPane.showInputDialog(this, "Document Name (e.g. Aadhaar Card):");
        if (docName == null || docName.trim().isEmpty()) return;

        String expiry = JOptionPane.showInputDialog(this, "Expiry Date (YYYY-MM-DD):");
        if (expiry == null || expiry.trim().isEmpty()) return;

        Identity existing = IdentityDAO.getIdentityByUser(sel.getId());
        String fName = existing != null ? existing.getFullName() : sel.getUsername();
        String fDob  = existing != null ? existing.getDob()      : "N/A";
        String fAddr = existing != null ? existing.getAddress()  : "N/A";

        boolean ok = IdentityDAO.issueDocumentToUser(sel.getId(), fName, fDob, fAddr,
                docName, expiry, category, "admin");
        if (ok) {
            UserDAO.updateTrustScore(sel.getId(), 10);
            ActivityLogDAO.logAction(sel.getId(), "ISSUED", docName + " (" + category + ")", "admin");
            JOptionPane.showMessageDialog(this,
                    "Document issued to " + sel.getUsername() + " successfully! Trust Score +10.");
            loadAllData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to issue document.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
