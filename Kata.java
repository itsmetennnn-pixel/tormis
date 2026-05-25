package jhin;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.print.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;

public class Kata {

    private final DefaultTableModel cartModel =
            new DefaultTableModel(new Object[]{"ID","Item","Qty","Price","Subtotal"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

    private final DefaultTableModel productModel =
            new DefaultTableModel(new Object[]{"ID","Product","Price","Stock"}, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

    private JLabel totalLabel;
    private JFrame frame;

    private static final String[][] CATEGORIES = {
        { "All"        },
        { "Rice Meals",   "Chicken Teriyaki", "Beef Pepper", "Pork Tonkatsu", "Chicken Curry", "Fried Chicken Meal" },
        { "Drinks",       "Iced Tea", "Softdrink", "Coffee", "Milk Tea", "Bottled Water" },
        { "Sides",        "Fries", "Nuggets", "Onion Rings", "Hotdog Sandwich", "Siomai (4 pcs)" },
        { "Specials",     "FOUR Combo", "Golden Ratio", "Deadly Flourish", "Jhin Deluxe Set", "Curtain Call" }
    };

    private String activeCategory = "All";
    private final List<Object[]> allProducts = new ArrayList<>();

    private static final Color BG_DARK   = new Color(10,  0,  20);
    private static final Color BG_MID    = new Color(25,  0,  45);
    private static final Color BG_PANEL  = new Color(35,  0,  60);
    private static final Color PURPLE    = new Color(120, 0, 160);
    private static final Color PURPLE_LT = new Color(180, 80, 255);
    private static final Color GOLD      = new Color(212, 175, 55);
    private static final Color RED_DARK  = new Color(139, 0,  0);
    private static final Color TEXT      = new Color(230, 210, 255);
    private static final Color SUBTEXT   = new Color(170, 140, 210);

    private final List<JButton> tabButtons = new ArrayList<>();

    public void showOrderingSystem() {

        initProductsTable();

        frame = new JFrame("JHIN POS — ORDER MANAGEMENT");
        frame.setSize(1100, 680);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JPanel bg = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,BG_DARK,0,getHeight(),BG_MID));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        bg.setLayout(null);
        bg.setBounds(0,0,1100,680);
        frame.setContentPane(bg);

        JLabel title = new JLabel("✦  THE FOURTH ACT  —  ORDER STAGE");
        title.setFont(new Font("Serif", Font.BOLD, 20));
        title.setForeground(new Color(200,120,255));
        title.setBounds(20, 10, 700, 35);
        bg.add(title);

        buildProductPanel(bg);
        buildCartPanel(bg);
        buildActionPanel(bg);

        frame.setVisible(true);
        loadProductsFromDB();
    }

    private void buildProductPanel(JPanel bg) {

        bg.add(sectionLabel("PRODUCT LIST", 20, 55));

        JTextField searchField = darkField(20, 80, 250, 25);
        bg.add(searchField);
        JButton searchBtn  = actionButton("Search", 280, 80, 80, 25, PURPLE, PURPLE_LT);
        JButton refreshBtn = actionButton("↺",      370, 80, 40, 25, BG_PANEL, PURPLE_LT);
        bg.add(searchBtn);
        bg.add(refreshBtn);

        int tabX = 20;
        int tabY = 112;
        for (String[] cat : CATEGORIES) {
            String label = cat[0];
            JButton tab = categoryTab(label, tabX, tabY);
            tab.addActionListener(e -> {
                activeCategory = label;
                searchField.setText("");
                refreshTabStyles();
                applyFilter("");
            });
            bg.add(tab);
            tabButtons.add(tab);
            tabX += tab.getPreferredSize().width + 6;
        }
        refreshTabStyles();

        JTable productTable = styledTable(productModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideColumn(productTable, 0);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        productTable.getColumnModel().getColumn(2).setPreferredWidth(70);
        productTable.getColumnModel().getColumn(3).setPreferredWidth(50);

        JScrollPane sp = darkScroll(productTable);
        sp.setBounds(20, 145, 410, 360);
        bg.add(sp);

        bg.add(miniLabel("Qty:", 20, 518));
        SpinnerNumberModel sm = new SpinnerNumberModel(1,1,999,1);
        JSpinner qtySpinner = new JSpinner(sm);
        styleSpinner(qtySpinner);
        qtySpinner.setBounds(55, 516, 70, 25);
        bg.add(qtySpinner);

        JButton addBtn = actionButton("➕  Add to Cart", 140, 515, 160, 28, GOLD, new Color(255,215,0));
        addBtn.setForeground(Color.BLACK);
        bg.add(addBtn);

        addBtn.addActionListener(e -> addToCart(productTable, (int) qtySpinner.getValue()));
        productTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) addToCart(productTable, (int) qtySpinner.getValue());
            }
        });

        searchBtn.addActionListener(e -> applyFilter(searchField.getText().trim()));
        refreshBtn.addActionListener(e -> {
            searchField.setText("");
            activeCategory = "All";
            refreshTabStyles();
            loadProductsFromDB();
        });
        searchField.addActionListener(e -> applyFilter(searchField.getText().trim()));
    }

    private void buildCartPanel(JPanel bg) {

        bg.add(sectionLabel("CART", 450, 55));

        JTable cartTable = styledTable(cartModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        hideColumn(cartTable, 0);
        cartTable.getColumnModel().getColumn(1).setPreferredWidth(185);
        cartTable.getColumnModel().getColumn(2).setPreferredWidth(40);
        cartTable.getColumnModel().getColumn(3).setPreferredWidth(65);
        cartTable.getColumnModel().getColumn(4).setPreferredWidth(70);

        JScrollPane sp = darkScroll(cartTable);
        sp.setBounds(450, 80, 370, 390);
        bg.add(sp);

        JButton editBtn   = actionButton("✎  Edit Qty",   450, 482, 130, 28, new Color(70,130,180), new Color(100,149,237));
        JButton removeBtn = actionButton("✖  Remove",     595, 482, 110, 28, RED_DARK, new Color(200,0,0));
        JButton clearBtn  = actionButton("✦  Clear All",  720, 482, 100, 28, BG_PANEL, new Color(120,0,0));
        bg.add(editBtn); bg.add(removeBtn); bg.add(clearBtn);

        totalLabel = new JLabel("TOTAL:  ₱0.00");
        totalLabel.setBounds(450, 520, 370, 35);
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        totalLabel.setForeground(GOLD);
        totalLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        bg.add(totalLabel);

        editBtn.addActionListener(e -> editCartRow(cartTable));
        removeBtn.addActionListener(e -> removeCartRow(cartTable));
        clearBtn.addActionListener(e -> { cartModel.setRowCount(0); recalcTotal(); });
    }

    private void buildActionPanel(JPanel bg) {

        bg.add(sectionLabel("ORDER ACTIONS", 845, 55));

        bg.add(miniLabel("Customer:", 845, 85));
        JTextField custField = darkField(845, 108, 210, 25);
        custField.setText("Walk-in");
        bg.add(custField);

        JButton placeBtn = actionButton("✦  PLACE ORDER", 845, 155, 210, 40, PURPLE, PURPLE_LT);
        placeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bg.add(placeBtn);

        JButton printBtn = actionButton("🖨  Print Receipt", 845, 208, 210, 32, BG_PANEL, GOLD);
        bg.add(printBtn);

        JButton viewBtn = actionButton("📋  View Orders", 845, 252, 210, 32, BG_PANEL, PURPLE_LT);
        bg.add(viewBtn);

        JSeparator sep = new JSeparator();
        sep.setBounds(845, 300, 210, 2);
        sep.setForeground(PURPLE);
        bg.add(sep);

        bg.add(miniLabel("TODAY'S ORDERS", 845, 312));
        JLabel statsLabel = new JLabel("Loading...");
        statsLabel.setBounds(845, 335, 210, 20);
        statsLabel.setForeground(SUBTEXT);
        statsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bg.add(statsLabel);

        JLabel revenueLabel = new JLabel("");
        revenueLabel.setBounds(845, 358, 210, 20);
        revenueLabel.setForeground(GOLD);
        revenueLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        bg.add(revenueLabel);

        JButton refreshStats = actionButton("↺ Refresh Stats", 845, 388, 140, 25, BG_PANEL, SUBTEXT);
        bg.add(refreshStats);

        placeBtn.addActionListener(e -> placeOrder(custField.getText().trim()));
        printBtn.addActionListener(e -> printReceipt(custField.getText().trim()));
        viewBtn.addActionListener(e -> viewOrderHistory());
        refreshStats.addActionListener(e -> loadStats(statsLabel, revenueLabel));

        loadStats(statsLabel, revenueLabel);
    }

    private void refreshTabStyles() {
        for (JButton btn : tabButtons) {
            boolean active = btn.getText().equals(activeCategory);
            btn.setBackground(active ? PURPLE : BG_PANEL);
            btn.setForeground(active ? Color.WHITE : SUBTEXT);
        }
    }

    private JButton categoryTab(String label, int x, int y) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(true);
        btn.setBorder(BorderFactory.createLineBorder(PURPLE, 1, true));
        btn.setBackground(BG_PANEL);
        btn.setForeground(SUBTEXT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setSize(btn.getPreferredSize());
        btn.setBounds(x, y, btn.getPreferredSize().width + 16, 22);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.getText().equals(activeCategory))
                    btn.setBackground(new Color(60, 0, 90));
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.getText().equals(activeCategory))
                    btn.setBackground(BG_PANEL);
            }
        });
        return btn;
    }

    private Set<String> activeCategoryNames() {
        if ("All".equals(activeCategory)) return null;
        for (String[] cat : CATEGORIES) {
            if (cat[0].equals(activeCategory)) {
                Set<String> names = new HashSet<>();
                for (int i = 1; i < cat.length; i++) names.add(cat[i]);
                return names;
            }
        }
        return null;
    }

    private void applyFilter(String keyword) {
        Set<String> catNames = activeCategoryNames();
        String kw = keyword.toLowerCase();
        productModel.setRowCount(0);
        for (Object[] row : allProducts) {
            String name = (String) row[1];
            if (catNames != null && !catNames.contains(name)) continue;
            if (!kw.isEmpty() && !name.toLowerCase().contains(kw)) continue;
            productModel.addRow(row);
        }
    }

    private void initProductsTable() {
        String createProducts =
            "CREATE TABLE IF NOT EXISTS products (" +
            "  id       INT AUTO_INCREMENT PRIMARY KEY," +
            "  name     VARCHAR(150) NOT NULL," +
            "  price    DOUBLE       NOT NULL," +
            "  stock    INT          NOT NULL DEFAULT 100" +
            ")";
        String createOrders =
            "CREATE TABLE IF NOT EXISTS orders (" +
            "  id            INT AUTO_INCREMENT PRIMARY KEY," +
            "  order_code    VARCHAR(30)    NOT NULL," +
            "  customer_name VARCHAR(100)," +
            "  total_amount  DOUBLE         NOT NULL," +
            "  order_date    TIMESTAMP      DEFAULT CURRENT_TIMESTAMP" +
            ")";
        String createDetails =
            "CREATE TABLE IF NOT EXISTS order_details (" +
            "  id          INT AUTO_INCREMENT PRIMARY KEY," +
            "  order_id    INT    NOT NULL," +
            "  product_id  INT    NOT NULL," +
            "  product_name VARCHAR(150)," +
            "  quantity    INT    NOT NULL," +
            "  unit_price  DOUBLE NOT NULL," +
            "  subtotal    DOUBLE NOT NULL," +
            "  FOREIGN KEY (order_id)   REFERENCES orders(id)," +
            "  FOREIGN KEY (product_id) REFERENCES products(id)" +
            ")";

        String[][] seeds = {
            {"Chicken Teriyaki","120"},{"Beef Pepper","140"},{"Pork Tonkatsu","130"},
            {"Chicken Curry","125"},{"Fried Chicken Meal","110"},
            {"Iced Tea","40"},{"Softdrink","35"},{"Coffee","50"},
            {"Milk Tea","70"},{"Bottled Water","25"},
            {"Fries","50"},{"Nuggets","60"},{"Onion Rings","55"},
            {"Hotdog Sandwich","45"},{"Siomai (4 pcs)","65"},
            {"FOUR Combo","444.4"},{"Golden Ratio","161.803"},
            {"Deadly Flourish","399"},{"Jhin Deluxe Set","350"},{"Curtain Call","444.4"}
        };

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            conn.createStatement().executeUpdate(createProducts);
            conn.createStatement().executeUpdate(createOrders);
            conn.createStatement().executeUpdate(createDetails);

            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM products");
            if (rs.next() && rs.getInt(1) == 0) {
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO products(name,price,stock) VALUES(?,?,100)");
                for (String[] s : seeds) {
                    ps.setString(1, s[0]);
                    ps.setDouble(2, Double.parseDouble(s[1]));
                    ps.executeUpdate();
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    private void loadProductsFromDB() {
        allProducts.clear();
        String sql = "SELECT id, name, price, stock FROM products ORDER BY id";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                allProducts.add(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    String.format("₱%.2f", rs.getDouble("price")),
                    rs.getInt("stock")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        applyFilter("");
    }

    private void addToCart(JTable productTable, int qty) {
        int row = productTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame, "Select a product first."); return; }

        int prodId    = (int)    productModel.getValueAt(row, 0);
        String name   = (String) productModel.getValueAt(row, 1);
        String priceS = (String) productModel.getValueAt(row, 2);
        double price  = Double.parseDouble(priceS.replace("₱","").replace(",",""));
        int stock     = (int)    productModel.getValueAt(row, 3);

        if (stock <= 0) { JOptionPane.showMessageDialog(frame, "Out of stock!"); return; }

        for (int i = 0; i < cartModel.getRowCount(); i++) {
            if ((int) cartModel.getValueAt(i, 0) == prodId) {
                int newQty = (int) cartModel.getValueAt(i, 2) + qty;
                if (newQty > stock) { JOptionPane.showMessageDialog(frame,"Not enough stock!"); return; }
                cartModel.setValueAt(newQty, i, 2);
                cartModel.setValueAt(String.format("₱%.2f", price * newQty), i, 4);
                recalcTotal();
                return;
            }
        }

        if (qty > stock) { JOptionPane.showMessageDialog(frame,"Not enough stock!"); return; }
        cartModel.addRow(new Object[]{
            prodId, name, qty,
            String.format("₱%.2f", price),
            String.format("₱%.2f", price * qty)
        });
        recalcTotal();
    }

    private void editCartRow(JTable cartTable) {
        int row = cartTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame,"Select a cart item first."); return; }
        String name    = (String) cartModel.getValueAt(row, 1);
        int currentQty = (int)   cartModel.getValueAt(row, 2);
        String input   = JOptionPane.showInputDialog(frame,
                "New quantity for: " + name, currentQty);
        if (input == null) return;
        try {
            int newQty = Integer.parseInt(input.trim());
            if (newQty <= 0) { cartModel.removeRow(row); }
            else {
                String priceS = (String) cartModel.getValueAt(row, 3);
                double price  = Double.parseDouble(priceS.replace("₱","").replace(",",""));
                cartModel.setValueAt(newQty, row, 2);
                cartModel.setValueAt(String.format("₱%.2f", price * newQty), row, 4);
            }
            recalcTotal();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,"Invalid number.");
        }
    }

    private void removeCartRow(JTable cartTable) {
        int row = cartTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(frame,"Select a cart item first."); return; }
        cartModel.removeRow(row);
        recalcTotal();
    }

    private void recalcTotal() {
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String sub = (String) cartModel.getValueAt(i, 4);
            total += Double.parseDouble(sub.replace("₱","").replace(",",""));
        }
        totalLabel.setText(String.format("TOTAL:  ₱%.2f", total));
    }

    private void placeOrder(String customer) {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame,"Cart is empty!"); return;
        }
        if (customer.isEmpty()) customer = "Walk-in";

        String orderCode = "ORD-"
            + new SimpleDateFormat("yyyyMMdd").format(new java.util.Date())
            + "-" + String.format("%04d", (int)(Math.random()*9000)+1000);

        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String sub = (String) cartModel.getValueAt(i, 4);
            total += Double.parseDouble(sub.replace("₱","").replace(",",""));
        }

        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            conn.setAutoCommit(false);

            PreparedStatement insOrder = conn.prepareStatement(
                "INSERT INTO orders(order_code,customer_name,total_amount) VALUES(?,?,?)",
                Statement.RETURN_GENERATED_KEYS);
            insOrder.setString(1, orderCode);
            insOrder.setString(2, customer);
            insOrder.setDouble(3, total);
            insOrder.executeUpdate();
            ResultSet keys = insOrder.getGeneratedKeys();
            keys.next();
            int orderId = keys.getInt(1);

            PreparedStatement insDet = conn.prepareStatement(
                "INSERT INTO order_details(order_id,product_id,product_name,quantity,unit_price,subtotal) VALUES(?,?,?,?,?,?)");
            PreparedStatement updStock = conn.prepareStatement(
                "UPDATE products SET stock = stock - ? WHERE id = ?");

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                int prodId  = (int)    cartModel.getValueAt(i, 0);
                String name = (String) cartModel.getValueAt(i, 1);
                int qty     = (int)    cartModel.getValueAt(i, 2);
                String ps   = (String) cartModel.getValueAt(i, 3);
                double price= Double.parseDouble(ps.replace("₱","").replace(",",""));
                double sub  = price * qty;

                insDet.setInt(1, orderId);
                insDet.setInt(2, prodId);
                insDet.setString(3, name);
                insDet.setInt(4, qty);
                insDet.setDouble(5, price);
                insDet.setDouble(6, sub);
                insDet.executeUpdate();

                updStock.setInt(1, qty);
                updStock.setInt(2, prodId);
                updStock.executeUpdate();
            }

            conn.commit();

            JOptionPane.showMessageDialog(frame,
                "✦  Order Placed Successfully!\n\n" +
                "Order Code : " + orderCode + "\n" +
                "Customer   : " + customer + "\n" +
                "Total      : ₱" + String.format("%.2f", total) + "\n\n" +
                "\u201cPerfection is complete.\u201d",
                "Order Confirmed", JOptionPane.INFORMATION_MESSAGE);

            cartModel.setRowCount(0);
            recalcTotal();
            loadProductsFromDB();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(frame,"Database error: " + ex.getMessage());
        }
    }

    private void printReceipt(String customer) {
        if (cartModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(frame,"Cart is empty!"); return;
        }
        if (customer.isEmpty()) customer = "Walk-in";

        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════╗\n");
        sb.append("║     JHIN POS SYSTEM      ║\n");
        sb.append("╚══════════════════════════╝\n");
        sb.append("Date: ").append(new SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date())).append("\n");
        sb.append("Customer: ").append(customer).append("\n");
        sb.append("──────────────────────────\n");
        double total = 0;
        for (int i = 0; i < cartModel.getRowCount(); i++) {
            String name = (String) cartModel.getValueAt(i, 1);
            int qty     = (int)    cartModel.getValueAt(i, 2);
            String sub  = (String) cartModel.getValueAt(i, 4);
            double s    = Double.parseDouble(sub.replace("₱","").replace(",",""));
            total += s;
            sb.append(String.format("%-18s x%d\n  %s\n", name, qty, sub));
        }
        sb.append("──────────────────────────\n");
        sb.append(String.format("TOTAL: ₱%.2f\n", total));
        sb.append("──────────────────────────\n");
        sb.append("\"Perfection is complete.\"\n");

        JTextArea ta = new JTextArea(sb.toString());
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ta.setEditable(false);
        ta.setBackground(Color.WHITE);
        ta.setForeground(Color.BLACK);

        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(320, 420));

        int opt = JOptionPane.showConfirmDialog(frame, sp,
                "Receipt Preview  —  Print?",
                JOptionPane.YES_NO_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (opt == JOptionPane.YES_OPTION) {
            PrinterJob job = PrinterJob.getPrinterJob();
            job.setJobName("JHIN Receipt");
            job.setPrintable((graphics, pageFormat, pageIndex) -> {
                if (pageIndex > 0) return Printable.NO_SUCH_PAGE;
                graphics.setFont(new Font("Monospaced", Font.PLAIN, 10));
                FontMetrics fm = graphics.getFontMetrics();
                int x = (int) pageFormat.getImageableX() + 5;
                int y = (int) pageFormat.getImageableY() + 15;
                for (String line : sb.toString().split("\n")) {
                    graphics.drawString(line, x, y);
                    y += fm.getHeight();
                }
                return Printable.PAGE_EXISTS;
            });
            if (job.printDialog()) {
                try { job.print(); }
                catch (PrinterException ex) {
                    JOptionPane.showMessageDialog(frame,"Print failed: " + ex.getMessage());
                }
            }
        }
    }

    private void viewOrderHistory() {
        DefaultTableModel histModel = new DefaultTableModel(
                new Object[]{"Order Code","Customer","Total","Date"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        String sql = "SELECT order_code, customer_name, total_amount, order_date " +
                     "FROM orders ORDER BY order_date DESC LIMIT 100";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                histModel.addRow(new Object[]{
                    rs.getString("order_code"),
                    rs.getString("customer_name"),
                    String.format("₱%.2f", rs.getDouble("total_amount")),
                    rs.getString("order_date")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }

        JTable tbl = styledTable(histModel);
        JScrollPane sp = darkScroll(tbl);
        sp.setPreferredSize(new Dimension(580, 350));

        JDialog dlg = new JDialog(frame, "Order History", true);
        dlg.getContentPane().setBackground(BG_DARK);
        dlg.getContentPane().setLayout(new BorderLayout(10,10));

        JLabel hdr = new JLabel("  ORDER HISTORY  (last 100)");
        hdr.setForeground(new Color(200,120,255));
        hdr.setFont(new Font("Serif", Font.BOLD, 16));
        hdr.setBorder(BorderFactory.createEmptyBorder(10,0,5,0));
        dlg.getContentPane().add(hdr, BorderLayout.NORTH);
        dlg.getContentPane().add(sp, BorderLayout.CENTER);

        tbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tbl.getSelectedRow();
                    if (row < 0) return;
                    String code = (String) histModel.getValueAt(row, 0);
                    showOrderDetails(code);
                }
            }
        });

        dlg.pack();
        dlg.setLocationRelativeTo(frame);
        dlg.setVisible(true);
    }

    private void showOrderDetails(String orderCode) {
        StringBuilder sb = new StringBuilder("Order: " + orderCode + "\n\n");
        String sql = "SELECT od.product_name, od.quantity, od.unit_price, od.subtotal " +
                     "FROM order_details od " +
                     "JOIN orders o ON od.order_id=o.id " +
                     "WHERE o.order_code=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sb.append(String.format("%-22s x%d  ₱%.2f  →  ₱%.2f\n",
                        rs.getString("product_name"),
                        rs.getInt("quantity"),
                        rs.getDouble("unit_price"),
                        rs.getDouble("subtotal")));
            }
        } catch (SQLException ex) { ex.printStackTrace(); }

        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane sp = new JScrollPane(ta);
        sp.setPreferredSize(new Dimension(480, 280));
        JOptionPane.showMessageDialog(frame, sp, "Order Details — " + orderCode,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadStats(JLabel countLabel, JLabel revenueLabel) {
        String sql = "SELECT COUNT(*) AS cnt, COALESCE(SUM(total_amount),0) AS rev " +
                     "FROM orders WHERE DATE(order_date)=CURDATE()";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                countLabel.setText(rs.getInt("cnt") + " orders today");
                revenueLabel.setText(String.format("Revenue: ₱%.2f", rs.getDouble("rev")));
            }
        } catch (SQLException ex) {
            countLabel.setText("Stats unavailable");
        }
    }

    private JLabel sectionLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 400, 22);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(PURPLE_LT);
        return l;
    }

    private JLabel miniLabel(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setBounds(x, y, 200, 20);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(SUBTEXT);
        return l;
    }

    private JTextField darkField(int x, int y, int w, int h) {
        JTextField f = new JTextField();
        f.setBounds(x, y, w, h);
        f.setBackground(BG_PANEL);
        f.setForeground(TEXT);
        f.setCaretColor(TEXT);
        f.setBorder(BorderFactory.createLineBorder(PURPLE, 1));
        f.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return f;
    }

    private JButton actionButton(String text, int x, int y, int w, int h,
                                  Color base, Color hover) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        btn.setBackground(base);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(hover); }
            public void mouseExited(MouseEvent e)  { btn.setBackground(base);  }
        });
        return btn;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable tbl = new JTable(model);
        tbl.setBackground(BG_PANEL);
        tbl.setForeground(TEXT);
        tbl.setGridColor(new Color(60, 0, 90));
        tbl.setSelectionBackground(PURPLE);
        tbl.setSelectionForeground(Color.WHITE);
        tbl.setRowHeight(24);
        tbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tbl.getTableHeader().setBackground(new Color(50, 0, 80));
        tbl.getTableHeader().setForeground(PURPLE_LT);
        tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tbl.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        tbl.setShowHorizontalLines(true);
        tbl.setShowVerticalLines(false);
        return tbl;
    }

    private JScrollPane darkScroll(JTable tbl) {
        JScrollPane sp = new JScrollPane(tbl);
        sp.getViewport().setBackground(BG_PANEL);
        sp.setBorder(BorderFactory.createLineBorder(PURPLE, 1));
        sp.getVerticalScrollBar().setBackground(BG_DARK);
        return sp;
    }

    private void styleSpinner(JSpinner sp) {
        sp.setBackground(BG_PANEL);
        sp.setForeground(TEXT);
        sp.setBorder(BorderFactory.createLineBorder(PURPLE, 1));
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setBackground(BG_PANEL);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setForeground(TEXT);
        ((JSpinner.DefaultEditor) sp.getEditor()).getTextField().setCaretColor(TEXT);
    }

    private void hideColumn(JTable tbl, int col) {
        tbl.getColumnModel().getColumn(col).setMinWidth(0);
        tbl.getColumnModel().getColumn(col).setMaxWidth(0);
        tbl.getColumnModel().getColumn(col).setPreferredWidth(0);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Kata().showOrderingSystem());
    }
}
