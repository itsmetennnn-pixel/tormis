package jhin;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AdminManagement extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new Object[]{"ID", "Username", "Role"}, 0) {
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

    private JTable adminTable;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> roleBox;

    private JLabel statusLabel;

    private int selectedAdminId = -1;

    private static final String MASTER_PASSWORD = "jhin4";

    private static final Color BG_PANEL  = new Color(35, 0, 60);
    private static final Color PURPLE_LT = new Color(180, 80, 255);

    private static final Color GREEN     = new Color(50, 160, 80);
    private static final Color BLUE      = new Color(50, 100, 180);
    private static final Color RED       = new Color(139, 0, 0);

    private static final Color TEXT      = new Color(230, 210, 255);
    private static final Color SUBTEXT   = new Color(170, 140, 210);
    private static final Color TITLE_CLR = new Color(200, 120, 255);

    public AdminManagement() {
        setOpaque(false);
        setLayout(null);

        buildUI();
        loadAdmins();
    }

    // ─────────────────────────────────────────────
    // PASSWORD HASHING
    // ─────────────────────────────────────────────
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());

            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // ─────────────────────────────────────────────
    // UI
    // ─────────────────────────────────────────────
    private void buildUI() {

        JLabel title = new JLabel("✦  ADMIN MANAGEMENT");
        title.setBounds(20, 10, 400, 30);
        title.setForeground(TITLE_CLR);
        title.setFont(new Font("Serif", Font.BOLD, 20));
        add(title);

        JPanel formCard = darkCard(20, 55, 320, 400);
        add(formCard);

        JLabel formTitle = sectionLabel("ADMIN DETAILS", 16, 14);
        formCard.add(formTitle);

        formCard.add(fieldLabel("Username:", 16, 50));
        usernameField = darkField(16, 72, 285, 28, formCard);

        formCard.add(fieldLabel("Password:", 16, 115));
        passwordField = new JPasswordField();
        stylePasswordField(passwordField);
        passwordField.setBounds(16, 137, 285, 28);
        formCard.add(passwordField);

        formCard.add(fieldLabel("Role:", 16, 180));

        roleBox = new JComboBox<>(new String[]{
                "Administrator",
                "Manager",
                "Cashier"
        });

        roleBox.setBounds(16, 202, 285, 30);
        roleBox.setBackground(new Color(20, 0, 38));
        roleBox.setForeground(TEXT);
        roleBox.setFocusable(false);
        formCard.add(roleBox);

        JSeparator sep = new JSeparator();
        sep.setBounds(16, 255, 285, 1);
        sep.setForeground(new Color(120, 0, 160, 80));
        formCard.add(sep);

        JButton addBtn = buildButton("➕ Add", 16, 275, 135, 34, GREEN, GREEN.brighter());
        JButton updateBtn = buildButton("✎ Update", 166, 275, 135, 34, BLUE, new Color(80, 130, 220));
        JButton deleteBtn = buildButton("✖ Delete", 16, 320, 135, 34, RED, Color.RED);
        JButton clearBtn = buildButton("✦ Clear", 166, 320, 135, 34, BG_PANEL, PURPLE_LT);

        formCard.add(addBtn);
        formCard.add(updateBtn);
        formCard.add(deleteBtn);
        formCard.add(clearBtn);

        statusLabel = new JLabel(" ");
        statusLabel.setBounds(16, 360, 285, 20);
        statusLabel.setForeground(SUBTEXT);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        formCard.add(statusLabel);

        JLabel tableTitle = new JLabel("SYSTEM ADMINS");
        tableTitle.setBounds(370, 55, 300, 20);
        tableTitle.setForeground(PURPLE_LT);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        add(tableTitle);

        adminTable = buildTable();
        hideColumn(adminTable, 0);

        JScrollPane sp = darkScroll(adminTable);
        sp.setBounds(370, 80, 500, 375);
        add(sp);

        adminTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        addBtn.addActionListener(e -> {
            if (verifyMasterPassword()) addAdmin();
        });

        updateBtn.addActionListener(e -> {
            if (verifyMasterPassword()) updateAdmin();
        });

        deleteBtn.addActionListener(e -> {
            if (verifyMasterPassword()) deleteAdmin();
        });

        clearBtn.addActionListener(e -> clearForm());
    }

    // ─────────────────────────────────────────────
    // CRUD
    // ─────────────────────────────────────────────
    private void addAdmin() {

        if (!validateInputs()) return;

        String sql = "INSERT INTO admins(username,password,role) VALUES(?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usernameField.getText().trim());
            ps.setString(2, hashPassword(new String(passwordField.getPassword())));
            ps.setString(3, roleBox.getSelectedItem().toString());

            ps.executeUpdate();

            setStatus("✔ Admin account created.", GREEN);

            clearForm();
            loadAdmins();

        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖ DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private void updateAdmin() {

        if (selectedAdminId < 0) {
            setStatus("✖ Select an admin first.", Color.RED);
            return;
        }

        if (!validateInputs()) return;

        String sql = "UPDATE admins SET username=?, password=?, role=? WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usernameField.getText().trim());
            ps.setString(2, hashPassword(new String(passwordField.getPassword())));
            ps.setString(3, roleBox.getSelectedItem().toString());
            ps.setInt(4, selectedAdminId);

            ps.executeUpdate();

            setStatus("✔ Admin updated.", GREEN);

            clearForm();
            loadAdmins();

        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖ DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private void deleteAdmin() {

        if (selectedAdminId < 0) {
            setStatus("✖ Select an admin first.", Color.RED);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected admin?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM admins WHERE id=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, selectedAdminId);
            ps.executeUpdate();

            setStatus("✔ Admin deleted.", GREEN);

            clearForm();
            loadAdmins();

        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖ DB Error: " + ex.getMessage(), Color.RED);
        }
    }

    private void loadAdmins() {

        tableModel.setRowCount(0);

        String sql = "SELECT id, username, role FROM admins ORDER BY id";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("role")
                });
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖ Failed to load admins.", Color.RED);
        }
    }

    // ─────────────────────────────────────────────
    // FORM
    // ─────────────────────────────────────────────
    private void populateForm() {
        int row = adminTable.getSelectedRow();
        if (row < 0) return;

        selectedAdminId = (int) tableModel.getValueAt(row, 0);
        usernameField.setText(tableModel.getValueAt(row, 1).toString());
        roleBox.setSelectedItem(tableModel.getValueAt(row, 2).toString());
        passwordField.setText("");
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        roleBox.setSelectedIndex(0);
        selectedAdminId = -1;
        adminTable.clearSelection();
        setStatus(" ", SUBTEXT);
    }

    private boolean validateInputs() {
        if (usernameField.getText().trim().isEmpty()) {
            setStatus("✖ Username required.", Color.RED);
            return false;
        }

        if (new String(passwordField.getPassword()).trim().isEmpty()) {
            setStatus("✖ Password required.", Color.RED);
            return false;
        }

        return true;
    }

    // ─────────────────────────────────────────────
    // MASTER PASSWORD
    // ─────────────────────────────────────────────
    private boolean verifyMasterPassword() {

        JPasswordField pf = new JPasswordField();

        int opt = JOptionPane.showConfirmDialog(
                this,
                pf,
                "Enter Master Password",
                JOptionPane.OK_CANCEL_OPTION);

        if (opt != JOptionPane.OK_OPTION) return false;

        return MASTER_PASSWORD.equals(new String(pf.getPassword()));
    }

    // ─────────────────────────────────────────────
    // STATUS
    // ─────────────────────────────────────────────
    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    // ─────────────────────────────────────────────
    // UI HELPERS
    // ─────────────────────────────────────────────
    private JPanel darkCard(int x, int y, int w, int h) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            }
        };
        card.setOpaque(false);
        card.setLayout(null);
        card.setBounds(x, y, w, h);
        return card;
    }

    private JLabel sectionLabel(String txt, int x, int y) {
        JLabel l = new JLabel(txt);
        l.setBounds(x, y, 250, 20);
        l.setForeground(PURPLE_LT);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private JLabel fieldLabel(String txt, int x, int y) {
        JLabel l = new JLabel(txt);
        l.setBounds(x, y, 250, 18);
        l.setForeground(SUBTEXT);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        return l;
    }

    private JTextField darkField(int x, int y, int w, int h, JPanel parent) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, h);
        f.setBackground(new Color(20, 0, 38));
        f.setForeground(TEXT);
        parent.add(f);
        return f;
    }

    private void stylePasswordField(JPasswordField f) {
        f.setBackground(new Color(20, 0, 38));
        f.setForeground(TEXT);
    }

    private JButton buildButton(String text, int x, int y, int w, int h,
                                Color base, Color hover) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        btn.setFocusPainted(false);
        btn.setBackground(base);
        btn.setForeground(Color.WHITE);
        return btn;
    }

    private JTable buildTable() {
        return new JTable(tableModel);
    }

    private JScrollPane darkScroll(JTable tbl) {
        return new JScrollPane(tbl);
    }

    private void hideColumn(JTable tbl, int col) {
        tbl.getColumnModel().getColumn(col).setMinWidth(0);
        tbl.getColumnModel().getColumn(col).setMaxWidth(0);
    }
}