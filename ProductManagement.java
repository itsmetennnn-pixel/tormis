package jhin;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ProductManagement extends JPanel {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private final DefaultTableModel tableModel =
            new DefaultTableModel(new Object[]{"ID", "Product Name", "Price", "Stock"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

    private JTextField nameField;
    private JTextField priceField;
    private JTextField stockField;
    private JTable productTable;
    private JLabel statusLabel;

    private int selectedProductId = -1;

    private static final String ADMIN_PASSWORD = "jhin4";

    private static final Color BG_DARK   = new Color(10,  0,  20);
    private static final Color BG_PANEL  = new Color(35,  0,  60);
    private static final Color PURPLE    = new Color(120, 0, 160);
    private static final Color PURPLE_LT = new Color(180, 80, 255);
    private static final Color GOLD      = new Color(212, 175, 55);
    private static final Color GREEN     = new Color(50,  160, 80);
    private static final Color RED_DARK  = new Color(139, 0,   0);
    private static final Color BLUE      = new Color(50,  100, 180);
    private static final Color TEXT      = new Color(230, 210, 255);
    private static final Color SUBTEXT   = new Color(170, 140, 210);
    private static final Color TITLE_CLR = new Color(200, 120, 255);

    public ProductManagement() {
        setOpaque(false);
        setLayout(null);
        buildUI();
        loadProducts();
    }

    private void buildUI() {

        JLabel title = new JLabel("✦  PRODUCT MANAGEMENT");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(TITLE_CLR);
        title.setBounds(20, 10, 500, 32);
        add(title);

        // ── Form card ────────────────────────────────────────────────────
        JPanel formCard = darkCard(20, 55, 310, 410);
        add(formCard);

        JLabel formTitle = cardLabel("PRODUCT DETAILS", 16, 14);
        formCard.add(formTitle);

        formCard.add(fieldLabel("Product Name:", 16, 48));
        nameField = darkField(16, 70, 278, 28, formCard);

        formCard.add(fieldLabel("Price (₱):", 16, 112));
        priceField = darkField(16, 134, 278, 28, formCard);

        formCard.add(fieldLabel("Stock Quantity:", 16, 178));
        stockField = darkField(16, 200, 278, 28, formCard);

        JSeparator sep = new JSeparator();
        sep.setBounds(16, 248, 278, 1);
        sep.setForeground(new Color(120, 0, 160, 80));
        formCard.add(sep);

        JButton addBtn    = buildBtn("➕  Add",    16,  262, 130, 32, GREEN,    GREEN.brighter());
        JButton updateBtn = buildBtn("✎  Update",  16,  302, 130, 32, BLUE,     new Color(80, 130, 220));
        JButton deleteBtn = buildBtn("✖  Delete", 162,  262, 130, 32, RED_DARK, new Color(200, 20, 20));
        JButton clearBtn  = buildBtn("✦  Clear",  162,  302, 130, 32, BG_PANEL, PURPLE_LT);

        formCard.add(addBtn);
        formCard.add(updateBtn);
        formCard.add(deleteBtn);
        formCard.add(clearBtn);

        statusLabel = new JLabel(" ");
        statusLabel.setBounds(16, 348, 278, 20);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusLabel.setForeground(SUBTEXT);
        formCard.add(statusLabel);

        JLabel hint = new JLabel("* Add / Update / Delete require the admin passcode.");
        hint.setBounds(16, 372, 278, 15);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        hint.setForeground(new Color(120, 90, 150));
        formCard.add(hint);

        // ── Product table ─────────────────────────────────────────────────
        JLabel tableTitle = new JLabel("PRODUCT INVENTORY");
        tableTitle.setBounds(350, 55, 300, 20);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableTitle.setForeground(PURPLE_LT);
        add(tableTitle);

        productTable = buildTable();
        hideColumn(productTable, 0);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(90);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(70);

        JScrollPane sp = darkScroll(productTable);
        sp.setBounds(350, 80, 530, 380);
        add(sp);

        productTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });

        addBtn.addActionListener(e -> { if (verifyPassword()) addProduct(); });
        updateBtn.addActionListener(e -> { if (verifyPassword()) updateProduct(); });
        deleteBtn.addActionListener(e -> { if (verifyPassword()) deleteProduct(); });
        clearBtn.addActionListener(e -> clearForm());
    }

    private void populateForm() {
        int row = productTable.getSelectedRow();
        if (row < 0) return;
        selectedProductId = (int) tableModel.getValueAt(row, 0);
        nameField.setText((String) tableModel.getValueAt(row, 1));
        String price = (String) tableModel.getValueAt(row, 2);
        priceField.setText(price.replace("₱", "").replace(",", "").trim());
        stockField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        setStatus("Row selected — ID: " + selectedProductId, SUBTEXT);
    }

    private boolean validateInputs() {
        String name  = nameField.getText().trim();
        String price = priceField.getText().trim();
        String stock = stockField.getText().trim();

        if (name.isEmpty()) {
            setStatus("✖  Product name cannot be empty.", new Color(220, 80, 80));
            nameField.requestFocus(); return false;
        }
        if (name.length() > 150) {
            setStatus("✖  Name too long (max 150 chars).", new Color(220, 80, 80));
            return false;
        }
        try {
            double p = Double.parseDouble(price);
            if (p < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            setStatus("✖  Enter a valid non-negative price.", new Color(220, 80, 80));
            priceField.requestFocus(); return false;
        }
        try {
            int s = Integer.parseInt(stock);
            if (s < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            setStatus("✖  Enter a valid non-negative stock quantity.", new Color(220, 80, 80));
            stockField.requestFocus(); return false;
        }
        return true;
    }

    private boolean verifyPassword() {
        JPasswordField pwField = new JPasswordField();
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel msg = new JLabel("Enter admin passcode to continue:");
        msg.setForeground(TITLE_CLR);
        msg.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(msg, BorderLayout.NORTH);
        panel.add(pwField, BorderLayout.CENTER);

        int opt = JOptionPane.showConfirmDialog(
                SwingUtilities.getWindowAncestor(this),
                panel, "THE FOURTH ACT — Authentication",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt != JOptionPane.OK_OPTION) return false;

        String entered = new String(pwField.getPassword());
        if (!entered.equals(ADMIN_PASSWORD)) {
            JOptionPane.showMessageDialog(
                    SwingUtilities.getWindowAncestor(this),
                    "Incorrect passcode. Access denied.",
                    "Authentication Failed", JOptionPane.ERROR_MESSAGE);
            setStatus("✖  Unauthorised access attempt.", new Color(220, 80, 80));
            return false;
        }
        return true;
    }

    private void addProduct() {
        if (!validateInputs()) return;
        String name  = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        int    stock = Integer.parseInt(stockField.getText().trim());

        String sql = "INSERT INTO products(name, price, stock) VALUES(?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, stock);
            ps.executeUpdate();
            setStatus("✔  Product \"" + name + "\" added.", GREEN);
            clearForm();
            loadProducts();
        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖  DB error: " + ex.getMessage(), new Color(220, 80, 80));
        }
    }

    private void updateProduct() {
        if (selectedProductId < 0) {
            setStatus("✖  Select a product to update.", new Color(220, 80, 80)); return;
        }
        if (!validateInputs()) return;
        String name  = nameField.getText().trim();
        double price = Double.parseDouble(priceField.getText().trim());
        int    stock = Integer.parseInt(stockField.getText().trim());

        String sql = "UPDATE products SET name=?, price=?, stock=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, stock);
            ps.setInt(4, selectedProductId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                setStatus("✔  Product updated (ID: " + selectedProductId + ").", GREEN);
                clearForm(); loadProducts();
            } else {
                setStatus("✖  No product found with that ID.", new Color(220, 80, 80));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖  DB error: " + ex.getMessage(), new Color(220, 80, 80));
        }
    }

    private void deleteProduct() {
        if (selectedProductId < 0) {
            setStatus("✖  Select a product to delete.", new Color(220, 80, 80)); return;
        }
        String name = nameField.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
                SwingUtilities.getWindowAncestor(this),
                "Delete product: \"" + name + "\" (ID: " + selectedProductId + ")?\nThis cannot be undone.",
                "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM products WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedProductId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                setStatus("✔  Product \"" + name + "\" deleted.", GOLD);
                clearForm(); loadProducts();
            } else {
                setStatus("✖  No product found with that ID.", new Color(220, 80, 80));
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            if (ex.getMessage() != null && ex.getMessage().contains("foreign key")) {
                setStatus("✖  Cannot delete: product is used in existing orders.", new Color(220, 80, 80));
            } else {
                setStatus("✖  DB error: " + ex.getMessage(), new Color(220, 80, 80));
            }
        }
    }

    public void loadProducts() {
        tableModel.setRowCount(0);
        String sql = "SELECT id, name, price, stock FROM products ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    String.format("₱%.2f", rs.getDouble("price")),
                    rs.getInt("stock")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            setStatus("✖  Failed to load products.", new Color(220, 80, 80));
        }
    }

    private void clearForm() {
        nameField.setText("");
        priceField.setText("");
        stockField.setText("");
        selectedProductId = -1;
        productTable.clearSelection();
        setStatus(" ", SUBTEXT);
    }

    private void setStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    // ── UI helpers ────────────────────────────────────────────────────────────

    private JPanel darkCard(int x, int y, int w, int h) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(120, 0, 160, 70));
                g2.setStroke(new BasicStroke(1));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.setColor(PURPLE);
                g2.fillRoundRect(0, 0, getWidth(), 3, 3, 3);
            }
        };
        card.setLayout(null);
        card.setOpaque(false);
        card.setBounds(x, y, w, h);
        return card;
    }

    private JLabel cardLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 280, 20);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(PURPLE_LT);
        return l;
    }

    private JLabel fieldLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 280, 18);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        l.setForeground(SUBTEXT);
        return l;
    }

    private JTextField darkField(int x, int y, int w, int h, JPanel parent) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, h);
        f.setBackground(new Color(20, 0, 38));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 0, 130), 1),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        parent.add(f);
        return f;
    }

    private JButton buildBtn(String text, int x, int y, int w, int h,
                              Color base, Color hoverColor) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getModel().isRollover() ? hoverColor :
                           getModel().isPressed()  ? base.darker() : base;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(255, 255, 255, 25));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setBounds(x, y, w, h);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JTable buildTable() {
        JTable tbl = new JTable(tableModel);
        tbl.setBackground(BG_PANEL);
        tbl.setForeground(TEXT);
        tbl.setGridColor(new Color(60, 0, 90));
        tbl.setSelectionBackground(PURPLE);
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setRowHeight(26);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        tbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader hdr = tbl.getTableHeader();
        hdr.setBackground(new Color(50, 0, 80));
        hdr.setForeground(PURPLE_LT);
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 12));
        hdr.setBorder(BorderFactory.createEmptyBorder());
        return tbl;
    }

    private JScrollPane darkScroll(JTable tbl) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(PURPLE, 1));
        sp.getVerticalScrollBar().setBackground(BG_DARK);
        return sp;
    }

    private void hideColumn(JTable tbl, int col) {
        tbl.getColumnModel().getColumn(col).setMinWidth(0);
        tbl.getColumnModel().getColumn(col).setMaxWidth(0);
        tbl.getColumnModel().getColumn(col).setPreferredWidth(0);
    }
}
