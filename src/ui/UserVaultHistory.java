package ui;

import database.IdentityDAO;
import database.ShareTokenDAO;
import models.Identity;
import models.User;
import utils.QRUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class UserVaultHistory extends JDialog {
    private JTable historyTable;
    private DefaultTableModel historyModel;
    private List<Identity> historyList;
    private final User activeUser;

    public UserVaultHistory(JFrame parent, User activeUser) {
        super(parent, "My Document Vault — " + activeUser.getUsername(), true);
        this.activeUser = activeUser;
        setSize(900, 480);
        setLocationRelativeTo(parent);
        buildUI();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 30, 20, 30));

        JLabel title = new JLabel("Personal Document Vault", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        mainPanel.add(title, BorderLayout.NORTH);

        historyModel = new DefaultTableModel(
                new String[]{"UID", "Category", "Document Type", "Type", "Expiry", "Status", "Issued By"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        historyTable = new JTable(historyModel);
        historyTable.setRowHeight(34);
        historyTable.setShowGrid(false);
        historyTable.setFillsViewportHeight(true);
        historyTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        historyTable.getTableHeader().setPreferredSize(new Dimension(100, 38));

        // Color status column
        historyTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, value, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    String status = (String) historyModel.getValueAt(row, 5);
                    if ("APPROVED".equals(status)) setForeground(new Color(46, 204, 113));
                    else if ("PENDING".equals(status)) setForeground(new Color(241, 196, 15));
                    else if ("TAMPERED".equals(status)) setForeground(new Color(231, 76, 60));
                    else if ("REJECTED".equals(status)) setForeground(new Color(231, 76, 60));
                    else setForeground(t.getForeground());
                }
                return this;
            }
        });

        mainPanel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        // Action buttons
        JPanel btnPanel = new JPanel(new GridLayout(1, 3, 15, 0));

        JButton btnOpen = new JButton("Open Document");
        btnOpen.setBackground(new Color(52, 152, 219));
        btnOpen.setForeground(Color.WHITE);
        btnOpen.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnShare = new JButton("Share (Generate Token)");
        btnShare.setBackground(new Color(142, 68, 173));
        btnShare.setForeground(Color.WHITE);
        btnShare.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnLog = new JButton("View Activity Log");
        btnLog.setBackground(new Color(230, 126, 34));
        btnLog.setForeground(Color.WHITE);
        btnLog.setFont(new Font("Segoe UI", Font.BOLD, 13));

        btnPanel.add(btnOpen);
        btnPanel.add(btnShare);
        btnPanel.add(btnLog);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        btnOpen.addActionListener(e -> openNativeDocument());
        btnShare.addActionListener(e -> shareSelectedDocument());
        btnLog.addActionListener(e -> new ActivityLogViewer((JFrame) getOwner(), activeUser).setVisible(true));

        setContentPane(mainPanel);
        loadData();
    }

    private void loadData() {
        historyModel.setRowCount(0);
        historyList = IdentityDAO.getAllIdentitiesByUser(activeUser.getId());
        for (Identity id : historyList) {
            String cat = id.getDocCategory() != null ? id.getDocCategory() : "OTHER";
            String dName = id.getDocName() != null ? id.getDocName() : "Document";
            String uid = id.getDocUid() != null ? id.getDocUid() : "-";
            historyModel.addRow(new Object[]{uid, cat, dName, id.getUploadType(), id.getDocExpiry(),
                    id.getVerificationStatus(), id.getIssuedBy()});
        }
    }

    private void openNativeDocument() {
        int row = historyTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a document first."); return; }
        try {
            String path = historyList.get(row).getDocumentPath();
            if ("ISSUED_DIRECT".equals(path)) {
                JOptionPane.showMessageDialog(this, "This document was issued directly by an authority. No file to open.", "Issued Document", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            File file = new File(path);
            if (!file.exists()) { JOptionPane.showMessageDialog(this, "File not found in vault.", "Missing File", JOptionPane.WARNING_MESSAGE); return; }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Cannot open file natively: " + ex.getMessage());
        }
    }

    private void shareSelectedDocument() {
        int row = historyTable.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an APPROVED document to share."); return; }
        Identity sel = historyList.get(row);
        if (!"APPROVED".equals(sel.getVerificationStatus())) {
            JOptionPane.showMessageDialog(this, "Only APPROVED documents can be shared.", "Cannot Share", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String token = ShareTokenDAO.createShareToken(sel.getDocUid());
        if (token == null) { JOptionPane.showMessageDialog(this, "Failed to generate share token."); return; }

        // Generate QR with share token info
        String payload = "SHARED IDENTITY DOCUMENT\n\nShare Token: " + token + "\nExpires: 24 hours from now\n\nVerify with Admin using this token.";
        ImageIcon qr = QRUtils.generateQR(payload);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.add(new JLabel("Share Token: " + token + "  (valid 24 hrs)", SwingConstants.CENTER), BorderLayout.NORTH);
        if (qr != null) panel.add(new JLabel(qr), BorderLayout.CENTER);
        panel.add(new JLabel("Admin can verify this document using the token above.", SwingConstants.CENTER), BorderLayout.SOUTH);

        JOptionPane.showMessageDialog(this, panel, "Document Share Token", JOptionPane.PLAIN_MESSAGE);
    }
}
