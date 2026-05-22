package ui;

import database.ActivityLogDAO;
import database.UserDAO;
import models.User;
import utils.Session;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private static final Color BG_DARK    = new Color(13, 17, 23);
    private static final Color BG_CARD    = new Color(22, 30, 42);
    private static final Color BORDER_COL = new Color(48, 65, 90);
    private static final Color FG_LABEL   = new Color(200, 212, 228);
    private static final Color FG_PLACEHOLDER = new Color(90, 105, 125);
    private static final Color FG_INPUT   = new Color(230, 237, 245);
    private static final Color BG_FIELD   = new Color(10, 14, 20);

    public LoginFrame() {
        setTitle("SecureVault — Digital Identity Portal");
        setSize(500, 560);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        buildUI();
    }

    private void buildUI() {
        // Full-window dark background
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG_DARK);
        setContentPane(root);

        // Center column — everything stacks in here
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBackground(BG_DARK);
        center.setPreferredSize(new Dimension(360, 480));

        // ── Icon ──
        JLabel icon = new JLabel("🔐");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(icon);
        center.add(Box.createVerticalStrut(10));

        // ── App Name ──
        JLabel lblTitle = new JLabel("SecureVault");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(lblTitle);
        center.add(Box.createVerticalStrut(5));

        JLabel lblSub = new JLabel("Digital Identity Management System");
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSub.setForeground(new Color(100, 115, 135));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(lblSub);
        center.add(Box.createVerticalStrut(28));

        // ── Card ──
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1, true),
                new EmptyBorder(30, 30, 30, 30)
        ));
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setMaximumSize(new Dimension(360, 240));

        // Username
        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(7));
        txtUsername = new JTextField();
        styleField(txtUsername, "Enter username");
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(18));

        // Password
        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(7));
        txtPassword = new JPasswordField();
        txtPassword.setEchoChar((char) 0);
        txtPassword.setText("Enter password");
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        txtPassword.setBackground(BG_FIELD);
        txtPassword.setForeground(FG_PLACEHOLDER);
        txtPassword.setCaretColor(FG_INPUT);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (String.valueOf(txtPassword.getPassword()).equals("Enter password")) {
                    txtPassword.setText("");
                    txtPassword.setEchoChar('•');
                    txtPassword.setForeground(FG_INPUT);
                }
            }
            public void focusLost(FocusEvent e) {
                if (txtPassword.getPassword().length == 0) {
                    txtPassword.setEchoChar((char) 0);
                    txtPassword.setForeground(FG_PLACEHOLDER);
                    txtPassword.setText("Enter password");
                }
            }
        });
        card.add(txtPassword);

        center.add(card);
        center.add(Box.createVerticalStrut(18));

        // ── Buttons ──
        JPanel btnRow = new JPanel(new GridLayout(1, 2, 12, 0));
        btnRow.setBackground(BG_DARK);
        btnRow.setMaximumSize(new Dimension(360, 46));
        btnRow.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnRow.add(makeBtn("LOGIN",    new Color(37, 118, 205)));
        JButton btnReg = makeBtn("REGISTER", new Color(34, 160, 90));
        btnRow.add(btnReg);
        center.add(btnRow);
        center.add(Box.createVerticalStrut(14));

        // ── Tagline ──
        JLabel tagline = new JLabel("Secured by SHA-256  ·  Blockchain Verified", SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        tagline.setForeground(new Color(55, 72, 95));
        tagline.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(tagline);

        root.add(center);

        // ── Button listeners pulled via reference ──
        for (Component c : btnRow.getComponents()) {
            JButton b = (JButton) c;
            if ("LOGIN".equals(b.getText()))
                b.addActionListener(e -> handleLogin());
            else
                b.addActionListener(e -> { new RegisterFrame().setVisible(true); dispose(); });
        }
        txtPassword.addActionListener(e -> handleLogin());
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(FG_LABEL);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private void styleField(JTextField field, String placeholder) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        field.setBackground(BG_FIELD);
        field.setForeground(FG_PLACEHOLDER);
        field.setCaretColor(FG_INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COL, 1),
                new EmptyBorder(10, 14, 10, 14)
        ));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setText(placeholder);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (field.getText().equals(placeholder)) {
                    field.setText("");
                    field.setForeground(FG_INPUT);
                }
            }
            public void focusLost(FocusEvent e) {
                if (field.getText().isEmpty()) {
                    field.setForeground(FG_PLACEHOLDER);
                    field.setText(placeholder);
                }
            }
        });
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (username.equals("Enter username") || username.isEmpty()
                || pass.equals("Enter password") || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your username and password.", "Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = UserDAO.loginUser(username, pass);
        if (user != null) {
            Session.setCurrentUser(user);
            ActivityLogDAO.logAction(user.getId(), "LOGIN", "-", username);
            if ("ADMIN".equalsIgnoreCase(user.getRole())) new AdminDashboard().setVisible(true);
            else new UserDashboard().setVisible(true);
            dispose();
        } else {
            String status = UserDAO.getAccountStatus(username);
            if ("PENDING".equals(status)) {
                JOptionPane.showMessageDialog(this,
                        "⏳  Your account is pending admin approval.", "Account Pending", JOptionPane.INFORMATION_MESSAGE);
            } else if ("SUSPENDED".equals(status)) {
                JOptionPane.showMessageDialog(this,
                        "🚫  Your account has been suspended.", "Account Suspended", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                        "Incorrect username or password.", "Login Failed", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
