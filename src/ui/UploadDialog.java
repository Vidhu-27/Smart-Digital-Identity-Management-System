package ui;

import database.IdentityDAO;
import database.RiskEngine;
import models.Identity;
import models.User;
import utils.HashUtils;
import utils.Session;
import database.ActivityLogDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.dnd.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

public class UploadDialog extends JDialog {
    private JTextField txtFullName, txtDob, txtAddress, txtDocExpiry;
    private JComboBox<String> cmbCategory, cmbDocType;
    private JLabel lblFileTarget;
    private File activeFile = null;

    private static final Map<String, String[]> CATEGORY_DOCS = new LinkedHashMap<>();
    static {
        CATEGORY_DOCS.put("IDENTITY",   new String[]{"Aadhaar Card", "PAN Card", "Passport", "Voter ID", "Other"});
        CATEGORY_DOCS.put("EDUCATION",  new String[]{"Class X Marksheet", "Class XII Marksheet", "Degree Certificate", "Diploma", "Other"});
        CATEGORY_DOCS.put("TRANSPORT",  new String[]{"Driving License", "Vehicle RC Book", "Other"});
        CATEGORY_DOCS.put("HEALTH",     new String[]{"Vaccination Card", "Medical Report", "Blood Group Card", "Other"});
        CATEGORY_DOCS.put("FINANCIAL",  new String[]{"Bank Statement", "ITR Document", "Salary Slip", "Other"});
        CATEGORY_DOCS.put("OTHER",      new String[]{"General Document", "Other"});
    }

    public UploadDialog(JFrame parent) {
        super(parent, "Secure Document Vault Upload", true);
        setSize(560, 620);
        setLocationRelativeTo(parent);
        buildUI();
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 30, 20, 30));

        JLabel title = new JLabel("Document Vault Submission", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mainPanel.add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 0, 8));

        User user = Session.getCurrentUser();
        Identity pastId = IdentityDAO.getIdentityByUser(user.getId());
        boolean isFirstTime = (user.getTrustScore() == 0 || pastId == null);

        if (isFirstTime) {
            formPanel.add(makeLabel("Full Name (Baseline):"));
            txtFullName = new JTextField(); formPanel.add(txtFullName);
            formPanel.add(makeLabel("Date of Birth (YYYY-MM-DD):"));
            txtDob = new JTextField(); formPanel.add(txtDob);
            formPanel.add(makeLabel("Permanent Address:"));
            txtAddress = new JTextField(); formPanel.add(txtAddress);
        } else {
            JLabel lblWelcome = new JLabel("<html><b>✓ Profile Recognized</b> — Baseline fields auto-filled from your account.</html>");
            lblWelcome.setForeground(new Color(46, 204, 113));
            formPanel.add(lblWelcome);
        }

        // Category selector
        formPanel.add(makeLabel("Document Category:"));
        cmbCategory = new JComboBox<>(CATEGORY_DOCS.keySet().toArray(new String[0]));
        cmbCategory.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        formPanel.add(cmbCategory);

        // Document type — updates dynamically
        formPanel.add(makeLabel("Document Type:"));
        cmbDocType = new JComboBox<>(CATEGORY_DOCS.get("IDENTITY"));
        cmbDocType.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cmbDocType.setEditable(true); // Allow typing custom document names
        formPanel.add(cmbDocType);

        cmbCategory.addActionListener(e -> {
            String selected = (String) cmbCategory.getSelectedItem();
            cmbDocType.removeAllItems();
            for (String s : CATEGORY_DOCS.getOrDefault(selected, new String[]{"Other"})) {
                cmbDocType.addItem(s);
            }
        });

        formPanel.add(makeLabel("Document Expiry Date (YYYY-MM-DD):"));
        txtDocExpiry = new JTextField(); formPanel.add(txtDocExpiry);

        // Drop target
        lblFileTarget = new JLabel("<html><center><b>DRAG & DROP FILE HERE</b><br><small>or click to browse</small></center></html>", SwingConstants.CENTER);
        lblFileTarget.setOpaque(true);
        lblFileTarget.setBackground(new Color(44, 62, 80));
        lblFileTarget.setForeground(Color.WHITE);
        lblFileTarget.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFileTarget.setPreferredSize(new Dimension(480, 90));
        lblFileTarget.setBorder(BorderFactory.createDashedBorder(new Color(100, 149, 237), 3, 5));
        setupDragAndDrop();

        JButton btnCommit = new JButton("Submit to Vault");
        btnCommit.setBackground(new Color(41, 128, 185));
        btnCommit.setForeground(Color.WHITE);
        btnCommit.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnCommit.addActionListener(e -> commitUpload(isFirstTime, pastId, user));

        JPanel bottomPanel = new JPanel(new BorderLayout(0, 10));
        bottomPanel.add(lblFileTarget, BorderLayout.CENTER);
        bottomPanel.add(btnCommit, BorderLayout.SOUTH);

        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        setContentPane(mainPanel);
    }

    private JLabel makeLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        return l;
    }

    private void setupDragAndDrop() {
        lblFileTarget.setDropTarget(new DropTarget() {
            public synchronized void drop(DropTargetDropEvent evt) {
                try {
                    evt.acceptDrop(DnDConstants.ACTION_COPY);
                    List<File> dropped = (List<File>) evt.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                    if (!dropped.isEmpty()) {
                        activeFile = dropped.get(0);
                        lblFileTarget.setText("✓  " + activeFile.getName());
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });
        lblFileTarget.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                JFileChooser chooser = new JFileChooser();
                if (chooser.showOpenDialog(UploadDialog.this) == JFileChooser.APPROVE_OPTION) {
                    activeFile = chooser.getSelectedFile();
                    lblFileTarget.setText("✓  " + activeFile.getName());
                }
            }
        });
    }

    private void commitUpload(boolean isFirstTime, Identity pastId, User user) {
        if (activeFile == null) {
            JOptionPane.showMessageDialog(this, "Please drop or select a document file.");
            return;
        }
        String dExpiry = txtDocExpiry.getText().trim();
        String dCategory = (String) cmbCategory.getSelectedItem();
        String dName = (String) cmbDocType.getSelectedItem();

        if (dExpiry.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Expiry date is required.");
            return;
        }

        String fName, fDob, fAddress;
        if (isFirstTime) {
            fName = txtFullName.getText().trim();
            fDob = txtDob.getText().trim();
            fAddress = txtAddress.getText().trim();
            if (fName.isEmpty() || fDob.isEmpty() || fAddress.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All baseline fields are required for your first submission.");
                return;
            }
        } else {
            fName = pastId.getFullName();
            fDob = pastId.getDob();
            fAddress = pastId.getAddress();
        }

        try {
            File destDir = new File("uploaded_docs");
            if (!destDir.exists()) destDir.mkdirs();
            File finalDoc = new File(destDir, user.getId() + "_" + System.currentTimeMillis() + "_" + activeFile.getName());
            java.nio.file.Files.copy(activeFile.toPath(), finalDoc.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            String hash = utils.HashUtils.generateFileHash(finalDoc.getAbsolutePath());

            // ── Run Anomaly Detection ──────────────────────────
            RiskEngine.RiskResult risk = RiskEngine.evaluate(user.getId(), hash, dExpiry, dCategory, dName);

            // Warn user if risk is significant
            if (risk.score >= 40) {
                StringBuilder msg = new StringBuilder("Risk Assessment Alert (Score: " + risk.score + " — " + RiskEngine.getTier(risk.score) + ")\n\n");
                for (RiskEngine.Flag f : risk.flags) {
                    msg.append("⚠ ").append(f.code).append("  [+").append(f.weight).append("]\n");
                    msg.append("  ").append(f.description).append("\n\n");
                }
                msg.append("Your submission will still proceed, but admin will see these risk flags.");
                JOptionPane.showMessageDialog(this, msg.toString(), "Anomaly Detected", JOptionPane.WARNING_MESSAGE);
            }

            boolean ok = IdentityDAO.applyForIdentity(user.getId(), fName, fDob, fAddress,
                    finalDoc.getAbsolutePath(), hash, dName, dExpiry, dCategory, "UPLOADED", "SELF",
                    risk.score, risk.flagsAsString());

            if (ok) {
                ActivityLogDAO.logAction(user.getId(), "UPLOAD", dName + " (" + dCategory + ") RISK=" + risk.score, user.getUsername());
                String msg = risk.isCritical()
                    ? "Document submitted. HIGH RISK flags detected — admin review required."
                    : "Document submitted successfully! Awaiting admin review.";
                JOptionPane.showMessageDialog(this, msg);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Database error. Could not save submission.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "System error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
