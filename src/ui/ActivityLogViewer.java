package ui;

import database.ActivityLogDAO;
import models.ActivityLog;
import models.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ActivityLogViewer extends JDialog {

    public ActivityLogViewer(JFrame parent, User user) {
        super(parent, "Activity Log — " + user.getUsername(), true);
        setSize(750, 420);
        setLocationRelativeTo(parent);
        buildUI(user);
    }

    private void buildUI(User user) {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel title = new JLabel("Access & Activity History", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        mainPanel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"#", "Timestamp", "Action", "Document / Context", "Performed By"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        List<ActivityLog> logs = ActivityLogDAO.getLogsForUser(user.getId());

        for (int i = 0; i < logs.size(); i++) {
            ActivityLog log = logs.get(i);
            model.addRow(new Object[]{
                    logs.size() - i,
                    log.getTimestamp(),
                    log.getAction(),
                    log.getDocUid(),
                    log.getPerformedBy()
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Color code rows by action type
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, value, sel, foc, row, col);
                setHorizontalAlignment(CENTER);
                if (!sel) {
                    String action = (String) model.getValueAt(row, 2);
                    if ("APPROVED".equals(action) || "ISSUED".equals(action)) {
                        setBackground(new Color(39, 174, 96, 40));
                    } else if ("REJECTED".equals(action) || "TAMPERED".equals(action) || "SUSPENDED".equals(action)) {
                        setBackground(new Color(231, 76, 60, 40));
                    } else if ("LOGIN".equals(action) || "LOGOUT".equals(action)) {
                        setBackground(new Color(52, 152, 219, 30));
                    } else {
                        setBackground(t.getBackground());
                    }
                }
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        mainPanel.add(scroll, BorderLayout.CENTER);

        JLabel lblCount = new JLabel("Total events: " + logs.size(), SwingConstants.CENTER);
        lblCount.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblCount.setForeground(new Color(149, 165, 166));
        mainPanel.add(lblCount, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }
}
