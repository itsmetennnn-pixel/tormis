package jhin;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class CustomerManagement extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new Object[]{"ID", "Customer Name", "Contact", "Address"}, 0) {
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };

    private JTable customerTable;

    private JTextField nameField;
    private JTextField contactField;
    private JTextArea addressArea;

    private JLabel statusLabel;

    private int selectedCustomerId = -1;

    // THEME COLORS

    private static final Color BG_PANEL  = new Color(35, 0, 60);
    private static final Color PURPLE    = new Color(120, 0, 160);
    private static final Color PURPLE_LT = new Color(180, 80, 255);

    private static final Color GREEN     = new Color(50, 160, 80);
    private static final Color BLUE      = new Color(50, 100, 180);
    private static final Color RED       = new Color(160, 40, 40);

    private static final Color TEXT      = new Color(230, 210, 255);
    private static final Color SUBTEXT   = new Color(170, 140, 210);
    private static final Color TITLE_CLR = new Color(200, 120, 255);

    public CustomerManagement() {

        setOpaque(false);
        setLayout(null);

        buildUI();
        loadCustomers();
    }

    private void buildUI() {

        JLabel title = new JLabel("✦ CUSTOMER MANAGEMENT");
        title.setBounds(20, 10, 400, 30);
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(TITLE_CLR);
        add(title);

        // FORM PANEL

        JPanel formCard = darkCard(20, 55, 320, 430);
        add(formCard);

        JLabel formTitle = cardLabel("CUSTOMER DETAILS", 16, 14);
        formCard.add(formTitle);

        formCard.add(fieldLabel("Customer Name:", 16, 48));
        nameField = darkField(16, 70, 285, 28, formCard);

        formCard.add(fieldLabel("Contact Number:", 16, 112));
        contactField = darkField(16, 134, 285, 28, formCard);

        formCard.add(fieldLabel("Address:", 16, 176));

        addressArea = new JTextArea();
        addressArea.setLineWrap(true);
        addressArea.setWrapStyleWord(true);
        addressArea.setBackground(new Color(20, 0, 38));
        addressArea.setForeground(TEXT);
        addressArea.setCaretColor(TEXT);
        addressArea.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        addressArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 0, 130), 1),
                BorderFactory.createEmptyBorder(6, 6, 6, 6)
        ));

        JScrollPane addrScroll = new JScrollPane(addressArea);
        addrScroll.setBounds(16, 198, 285, 80);
        addrScroll.setBorder(null);

        formCard.add(addrScroll);

        // BUTTONS 

        JButton addBtn = buildBtn(
                "➕ Add",
                16, 300, 130, 32,
                GREEN, GREEN.brighter()
        );

        JButton updateBtn = buildBtn(
                "✎ Update",
                170, 300, 130, 32,
                BLUE, new Color(80,130,220)
        );

        JButton deleteBtn = buildBtn(
                "✖ Delete",
                16, 345, 130, 32,
                RED, RED.brighter()
        );

        JButton clearBtn = buildBtn(
                "✦ Clear",
                170, 345, 130, 32,
                BG_PANEL, PURPLE_LT
        );

        formCard.add(addBtn);
        formCard.add(updateBtn);
        formCard.add(deleteBtn);
        formCard.add(clearBtn);

        statusLabel = new JLabel(" ");
        statusLabel.setBounds(16, 390, 285, 20);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusLabel.setForeground(SUBTEXT);
        formCard.add(statusLabel);

        // TABLE SECTION 

        JLabel tableTitle = new JLabel("CUSTOMER RECORDS");
        tableTitle.setBounds(360, 55, 300, 20);
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableTitle.setForeground(PURPLE_LT);
        add(tableTitle);

        customerTable = buildTable();

        hideColumn(customerTable, 0);

        customerTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        customerTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        customerTable.getColumnModel().getColumn(3).setPreferredWidth(260);

        JScrollPane sp = darkScroll(customerTable);
        sp.setBounds(360, 80, 520, 405);

        add(sp);

        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateForm();
            }
        });

        //  ACTIONS 

        addBtn.addActionListener(e -> addCustomer());

        updateBtn.addActionListener(e -> updateCustomer());

        deleteBtn.addActionListener(e -> deleteCustomer());

        clearBtn.addActionListener(e -> clearForm());
    }

    private void populateForm() {

        int row = customerTable.getSelectedRow();

        if (row < 0) return;

        selectedCustomerId = (int) tableModel.getValueAt(row, 0);

        nameField.setText((String) tableModel.getValueAt(row, 1));

        contactField.setText((String) tableModel.getValueAt(row, 2));

        addressArea.setText((String) tableModel.getValueAt(row, 3));

        setStatus("Selected customer ID: " + selectedCustomerId, SUBTEXT);
    }

    private boolean validateInputs() {

        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String address = addressArea.getText().trim();

        if (name.isEmpty()) {
            setStatus("✖ Customer name required.", RED);
            return false;
        }

        if (contact.isEmpty()) {
            setStatus("✖ Contact number required.", RED);
            return false;
        }

        if (address.isEmpty()) {
            setStatus("✖ Address required.", RED);
            return false;
        }

        return true;
    }

    private void addCustomer() {

        if (!validateInputs()) return;

        String sql =
                "INSERT INTO customers(name, contact, address) VALUES(?,?,?)";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, contactField.getText().trim());
            ps.setString(3, addressArea.getText().trim());

            ps.executeUpdate();

            setStatus("✔ Customer added successfully.", GREEN);

            clearForm();
            loadCustomers();

        } catch (SQLException ex) {

            ex.printStackTrace();

            setStatus("✖ Database error.", RED);
        }
    }

    private void updateCustomer() {

        if (selectedCustomerId < 0) {
            setStatus("✖ Select a customer first.", RED);
            return;
        }

        if (!validateInputs()) return;

        String sql =
                "UPDATE customers SET name=?, contact=?, address=? WHERE id=?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setString(1, nameField.getText().trim());
            ps.setString(2, contactField.getText().trim());
            ps.setString(3, addressArea.getText().trim());

            ps.setInt(4, selectedCustomerId);

            ps.executeUpdate();

            setStatus("✔ Customer updated.", GREEN);

            clearForm();
            loadCustomers();

        } catch (SQLException ex) {

            ex.printStackTrace();

            setStatus("✖ Database error.", RED);
        }
    }

    private void deleteCustomer() {

        if (selectedCustomerId < 0) {
            setStatus("✖ Select a customer first.", RED);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete selected customer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM customers WHERE id=?";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            ps.setInt(1, selectedCustomerId);

            ps.executeUpdate();

            setStatus("✔ Customer deleted.", GREEN);

            clearForm();
            loadCustomers();

        } catch (SQLException ex) {

            ex.printStackTrace();

            setStatus("✖ Cannot delete customer linked to orders.", RED);
        }
    }

    public void loadCustomers() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT id, name, contact, address FROM customers ORDER BY id";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {

            while (rs.next()) {

                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("address")
                });
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            setStatus("✖ Failed to load customers.", RED);
        }
    }

    private void clearForm() {

        nameField.setText("");
        contactField.setText("");
        addressArea.setText("");

        selectedCustomerId = -1;

        customerTable.clearSelection();

        setStatus(" ", SUBTEXT);
    }

    private void setStatus(String msg, Color color) {

        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    //UI HELPERS

    private JPanel darkCard(int x, int y, int w, int h) {

        JPanel card = new JPanel() {

            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g;

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(BG_PANEL);

                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);

                g2.setColor(new Color(120,0,160,70));

                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,16,16);
            }
        };

        card.setOpaque(false);
        card.setLayout(null);
        card.setBounds(x,y,w,h);

        return card;
    }

    private JLabel cardLabel(String txt, int x, int y) {

        JLabel l = new JLabel(txt);

        l.setBounds(x,y,250,20);

        l.setFont(new Font("Segoe UI", Font.BOLD, 12));

        l.setForeground(PURPLE_LT);

        return l;
    }

    private JLabel fieldLabel(String txt, int x, int y) {

        JLabel l = new JLabel(txt);

        l.setBounds(x,y,250,18);

        l.setForeground(SUBTEXT);

        l.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        return l;
    }

    private JTextField darkField(
            int x, int y, int w, int h, JPanel parent
    ) {

        JTextField f = new JTextField();

        f.setBounds(x,y,w,h);

        f.setBackground(new Color(20,0,38));
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);

        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90,0,130),1),
                BorderFactory.createEmptyBorder(2,6,2,6)
        ));

        parent.add(f);

        return f;
    }

    private JButton buildBtn(
            String text,
            int x, int y, int w, int h,
            Color base, Color hover
    ) {

        JButton btn = new JButton(text) {

            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                Color bg = getModel().isRollover()
                        ? hover
                        : base;

                g2.setColor(bg);

                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        btn.setBounds(x,y,w,h);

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

        tbl.setSelectionBackground(PURPLE);
        tbl.setSelectionForeground(Color.WHITE);

        tbl.setGridColor(new Color(60,0,90));

        tbl.setRowHeight(26);

        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JTableHeader hdr = tbl.getTableHeader();

        hdr.setBackground(new Color(50,0,80));
        hdr.setForeground(PURPLE_LT);

        hdr.setFont(new Font("Segoe UI", Font.BOLD, 12));

        return tbl;
    }

    private JScrollPane darkScroll(JTable tbl) {

        JScrollPane sp = new JScrollPane(tbl);

        sp.getViewport().setBackground(BG_PANEL);

        sp.setBorder(BorderFactory.createLineBorder(PURPLE,1));

        return sp;
    }

    private void hideColumn(JTable tbl, int col) {

        tbl.getColumnModel().getColumn(col).setMinWidth(0);
        tbl.getColumnModel().getColumn(col).setMaxWidth(0);
        tbl.getColumnModel().getColumn(col).setPreferredWidth(0);
    }
}