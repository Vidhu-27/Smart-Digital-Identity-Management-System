package ui;

import database.IdentityDAO;
import models.Identity;
import models.User;
import utils.QRUtils;
import utils.Session;
import database.ActivityLogDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class UserDashboard extends JFrame {
    private JLabel lblWelcome, lblTrustScoreValue, lblTrustLevelBadge, lblStatusValue, lblIdentityLinked, lblExpiry;
    private JButton btnSubmit, btnGenerateQR, btnLogout;
    private JTabbedPane walletTabs;

    public UserDashboard() {
        setTitle("SecureVault — Digital Identity Wallet");
        setSize(960, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadStatus();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBorder(new EmptyBorder(25, 35, 25, 35));
        setContentPane(mainPanel);

        // ── Header ──
        JPanel headerPanel = new JPanel(new BorderLayout());
        lblWelcome = new JLabel("SECURE VAULT", JLabel.LEFT);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        btnLogout = new JButton("DISCONNECT");
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 12));
        headerPanel.add(lblWelcome, BorderLayout.WEST);
        headerPanel.add(btnLogout, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // ── Left Profile Card ──
        JPanel profileCard = new JPanel(new BorderLayout(0, 10));
        profileCard.setPreferredSize(new Dimension(260, 0));
        profileCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 80)),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Account icon placeholder
        JLabel iconLabel = new JLabel("ID", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        iconLabel.setForeground(new Color(100, 120, 150));
        iconLabel.setOpaque(true);
        iconLabel.setBackground(new Color(30, 40, 55));
        iconLabel.setPreferredSize(new Dimension(64, 64));
        JPanel iconWrap = new JPanel(new FlowLayout(FlowLayout.CENTER));
        iconWrap.setOpaque(false);
        iconWrap.add(iconLabel);
        profileCard.add(iconWrap, BorderLayout.NORTH);

        JPanel statsPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        JLabel lblTrustTitle = new JLabel("GLOBAL TRUST SCORE", SwingConstants.CENTER);
        lblTrustTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTrustTitle.setForeground(new Color(149, 165, 166));
        lblTrustScoreValue = new JLabel("0", SwingConstants.CENTER);
        lblTrustScoreValue.setFont(new Font("Arial", Font.BOLD, 44));
        lblTrustScoreValue.setForeground(Color.GRAY);
        lblTrustLevelBadge = new JLabel("NO DOCUMENTS", SwingConstants.CENTER);
        lblTrustLevelBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblTrustLevelBadge.setForeground(new Color(100, 110, 125));

        JLabel lblStatusTitle = new JLabel("Latest Status:", SwingConstants.CENTER);
        lblStatusTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblStatusValue = new JLabel("UNINITIALIZED", SwingConstants.CENTER);
        lblStatusValue.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel lblIdTitle = new JLabel("Latest Document:", SwingConstants.CENTER);
        lblIdTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblIdentityLinked = new JLabel("None", SwingConstants.CENTER);
        lblIdentityLinked.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JLabel lblExpiryTitle = new JLabel("Expiry Date:", SwingConstants.CENTER);
        lblExpiryTitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblExpiry = new JLabel("N/A", SwingConstants.CENTER);
        lblExpiry.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblExpiry.setForeground(new Color(243, 156, 18));

        statsPanel.add(lblTrustTitle);
        statsPanel.add(lblTrustScoreValue);
        statsPanel.add(lblTrustLevelBadge);
        statsPanel.add(new JSeparator());
        statsPanel.add(lblStatusTitle);
        statsPanel.add(lblStatusValue);
        statsPanel.add(lblIdTitle);
        statsPanel.add(lblIdentityLinked);
        statsPanel.add(lblExpiryTitle);
        statsPanel.add(lblExpiry);

        profileCard.add(statsPanel, BorderLayout.CENTER);

        // ── Action Buttons under profile ──
        JPanel profileBtns = new JPanel(new GridLayout(3, 1, 0, 8));
        btnSubmit = new JButton("UPLOAD DOCUMENT");
        btnSubmit.setBackground(new Color(41, 128, 185));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnGenerateQR = new JButton("GENERATE QR PROOF");
        btnGenerateQR.setBackground(new Color(142, 68, 173));
        btnGenerateQR.setForeground(Color.WHITE);
        btnGenerateQR.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnGenerateQR.setVisible(false);

        JButton btnHistory = new JButton("MY VAULT HISTORY");
        btnHistory.setBackground(new Color(230, 126, 34));
        btnHistory.setForeground(Color.WHITE);
        btnHistory.setFont(new Font("Segoe UI", Font.BOLD, 13));

        profileBtns.add(btnSubmit);
        profileBtns.add(btnGenerateQR);
        profileBtns.add(btnHistory);
        profileCard.add(profileBtns, BorderLayout.SOUTH);

        mainPanel.add(profileCard, BorderLayout.WEST);

        // ── Right Document Wallet (Tabbed) ──
        walletTabs = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        walletTabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        walletTabs.addTab("ALL",        buildCategoryPanel(null));
        walletTabs.addTab("IDENTITY",   buildCategoryPanel("IDENTITY"));
        walletTabs.addTab("EDUCATION",  buildCategoryPanel("EDUCATION"));
        walletTabs.addTab("TRANSPORT",  buildCategoryPanel("TRANSPORT"));
        walletTabs.addTab("HEALTH",     buildCategoryPanel("HEALTH"));
        walletTabs.addTab("FINANCIAL",  buildCategoryPanel("FINANCIAL"));
        mainPanel.add(walletTabs, BorderLayout.CENTER);

        // ── Listeners ──
        btnLogout.addActionListener(e -> {
            ActivityLogDAO.logAction(Session.getCurrentUser().getId(), "LOGOUT", "-", Session.getCurrentUser().getUsername());
            Session.logout();
            new LoginFrame().setVisible(true);
            this.dispose();
        });
        btnSubmit.addActionListener(e -> {
            new UploadDialog(this).setVisible(true);
            loadStatus();
            refreshWalletTabs();
        });
        btnGenerateQR.addActionListener(e -> generateUserQR());
        btnHistory.addActionListener(e -> new UserVaultHistory(this, Session.getCurrentUser()).setVisible(true));
    }

    private JPanel buildCategoryPanel(String category) {
        JPanel panel = new JPanel(new BorderLayout());
        String[] cols = {"Category", "Document", "Type", "Expiry", "Status"};
        javax.swing.table.DefaultTableModel model = new javax.swing.table.DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        User user = Session.getCurrentUser();
        if (user != null) {
            List<Identity> ids = (category == null)
                    ? IdentityDAO.getAllIdentitiesByUser(user.getId())
                    : IdentityDAO.getAllIdentitiesByUserAndCategory(user.getId(), category);
            for (Identity id : ids) {
                String cat = id.getDocCategory() != null ? id.getDocCategory() : "OTHER";
                model.addRow(new Object[]{cat, id.getDocName(), id.getUploadType(), id.getDocExpiry(), id.getVerificationStatus()});
            }
        }

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));

        table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    String status = (String) model.getValueAt(row, 4);
                    if ("APPROVED".equals(status)) setForeground(new Color(46, 204, 113));
                    else if ("PENDING".equals(status)) setForeground(new Color(241, 196, 15));
                    else setForeground(new Color(231, 76, 60));
                }
                return this;
            }
        });

        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void refreshWalletTabs() {
        walletTabs.removeAll();
        walletTabs.addTab("ALL",        buildCategoryPanel(null));
        walletTabs.addTab("IDENTITY",   buildCategoryPanel("IDENTITY"));
        walletTabs.addTab("EDUCATION",  buildCategoryPanel("EDUCATION"));
        walletTabs.addTab("TRANSPORT",  buildCategoryPanel("TRANSPORT"));
        walletTabs.addTab("HEALTH",     buildCategoryPanel("HEALTH"));
        walletTabs.addTab("FINANCIAL",  buildCategoryPanel("FINANCIAL"));
    }

    private void generateUserQR() {
        User user = database.UserDAO.getUserById(Session.getCurrentUser().getId());
        List<Identity> allIds = IdentityDAO.getAllIdentitiesByUser(user.getId());
        if (allIds == null || allIds.isEmpty()) return;

        Identity latest = allIds.get(0);
        StringBuilder payload = new StringBuilder();
        payload.append("DIGITAL IDENTITY WALLET\n\n");
        payload.append("Holder: ").append(latest.getFullName()).append("\n");
        payload.append("DOB: ").append(latest.getDob()).append("\n");
        payload.append("Trust Score: ").append(user.getTrustScore()).append("\n\n");
        payload.append("Document Ledger:\n");
        for (int i = 0; i < allIds.size(); i++) {
            Identity id = allIds.get(i);
            String dName = id.getDocName() != null ? id.getDocName() : "Document";
            String expiry = id.getDocExpiry() != null ? id.getDocExpiry() : "N/A";
            payload.append(i + 1).append(". ").append(dName).append(" [").append(id.getDocCategory()).append("]\n");
            payload.append("   Status: ").append(id.getVerificationStatus()).append(" | Expires: ").append(expiry).append("\n");
        }
        ImageIcon qr = QRUtils.generateQR(payload.toString());
        if (qr != null)
            JOptionPane.showMessageDialog(this, new JLabel(qr), "QR Identity Proof", JOptionPane.PLAIN_MESSAGE);
    }

    private void loadStatus() {
        User user = database.UserDAO.getUserById(Session.getCurrentUser().getId());
        Session.setCurrentUser(user);
        lblWelcome.setText("WELCOME, " + user.getUsername().toUpperCase());
        lblTrustScoreValue.setText(String.valueOf(user.getTrustScore()));
        int score = user.getTrustScore();
        if (score <= 0) {
            lblTrustScoreValue.setForeground(Color.GRAY);
            lblTrustLevelBadge.setText("● UNVERIFIED");
            lblTrustLevelBadge.setForeground(new Color(100, 110, 125));
        } else if (score <= 10) {
            lblTrustScoreValue.setForeground(new Color(231, 76, 60));
            lblTrustLevelBadge.setText("● LOW TRUST");
            lblTrustLevelBadge.setForeground(new Color(231, 76, 60));
        } else if (score <= 30) {
            lblTrustScoreValue.setForeground(new Color(243, 156, 18));
            lblTrustLevelBadge.setText("● MEDIUM TRUST");
            lblTrustLevelBadge.setForeground(new Color(243, 156, 18));
        } else if (score <= 70) {
            lblTrustScoreValue.setForeground(new Color(46, 204, 113));
            lblTrustLevelBadge.setText("● HIGH TRUST");
            lblTrustLevelBadge.setForeground(new Color(46, 204, 113));
        } else {
            lblTrustScoreValue.setForeground(new Color(52, 152, 219));
            lblTrustLevelBadge.setText("★ ELITE TRUST");
            lblTrustLevelBadge.setForeground(new Color(52, 152, 219));
        }

        Identity identity = IdentityDAO.getIdentityByUser(user.getId());
        if (identity != null) {
            String status = identity.getVerificationStatus();
            lblStatusValue.setText(status);
            lblStatusValue.setForeground("APPROVED".equals(status) ? new Color(46, 204, 113)
                    : "PENDING".equals(status) ? new Color(241, 196, 15) : new Color(231, 76, 60));
            lblIdentityLinked.setText(identity.getDocName() != null ? identity.getDocName() : "Unknown");

            String expiry = identity.getDocExpiry() != null ? identity.getDocExpiry() : "N/A";
            lblExpiry.setText(expiry);
            colorExpiry(expiry);

            if ("PENDING".equals(status)) {
                btnSubmit.setText("AWAITING REVIEW");
                btnSubmit.setEnabled(false);
                btnGenerateQR.setVisible(false);
            } else if ("APPROVED".equals(status)) {
                btnSubmit.setText("STACK DOCUMENT (+10)");
                btnSubmit.setEnabled(true);
                btnSubmit.setBackground(new Color(39, 174, 96));
                btnGenerateQR.setVisible(true);
            } else {
                btnSubmit.setText("RESUBMIT DOCUMENT");
                btnSubmit.setEnabled(true);
                btnSubmit.setBackground(new Color(211, 84, 0));
                btnGenerateQR.setVisible(false);
            }
        } else {
            lblStatusValue.setText("UNINITIALIZED");
            lblStatusValue.setForeground(Color.GRAY);
            lblIdentityLinked.setText("None");
            lblExpiry.setText("N/A");
            btnSubmit.setText("INITIALIZE VAULT");
            btnSubmit.setEnabled(true);
        }

        checkExpiryAlerts(user);
        refreshWalletTabs();
    }

    private void colorExpiry(String expiry) {
        try {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(expiry));
            if (days < 0) lblExpiry.setForeground(new Color(231, 76, 60));
            else if (days <= 30) lblExpiry.setForeground(new Color(231, 76, 60));
            else if (days <= 90) lblExpiry.setForeground(new Color(243, 156, 18));
            else lblExpiry.setForeground(new Color(46, 204, 113));
        } catch (DateTimeParseException | NullPointerException e) {
            lblExpiry.setForeground(new Color(149, 165, 166));
        }
    }

    private void checkExpiryAlerts(User user) {
        List<Identity> allIds = IdentityDAO.getAllIdentitiesByUser(user.getId());
        if (allIds == null || allIds.isEmpty()) return;
        StringBuilder warnings = new StringBuilder();
        for (Identity id : allIds) {
            if (id.getDocExpiry() == null || id.getDocExpiry().isEmpty()) continue;
            try {
                long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDate.parse(id.getDocExpiry()));
                String nm = id.getDocName() != null ? id.getDocName() : "Document";
                if (days < 0) warnings.append("  EXPIRED: ").append(nm).append(" (").append(Math.abs(days)).append(" days ago)\n");
                else if (days <= 30) warnings.append("  WARNING: ").append(nm).append(" expires in ").append(days).append(" day(s)\n");
            } catch (DateTimeParseException ignored) {}
        }
        if (warnings.length() > 0)
            JOptionPane.showMessageDialog(this,
                    "Document Expiry Alert:\n\n" + warnings + "\nPlease renew these documents soon.",
                    "Expiry Alert", JOptionPane.WARNING_MESSAGE);
    }
}
