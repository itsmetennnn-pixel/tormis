package jhin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.*;
import java.time.format.*;
import java.util.Locale;

public class Dashboard {

    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JLabel clockLabel;
    private JLabel dateLabel;
    private String currentUser;

    private static final Color ACCENT       = new Color(120, 0, 160);
    private static final Color ACCENT_HOVER = new Color(180, 80, 255);
    private static final Color TITLE_COLOR  = new Color(200, 120, 255);
    private static final Color TEXT_WHITE   = Color.WHITE;
    private static final Color TEXT_DIM     = new Color(180, 160, 200);
    private static final Color CARD_BG      = new Color(30, 5, 55);

    public Dashboard(String username) {
        this.currentUser = username;
        initialize();
    }

    public static void open(String username) {
        EventQueue.invokeLater(() -> {
            Dashboard dash = new Dashboard(username);
            dash.frame.setVisible(true);
        });
    }

    private void initialize() {
        frame = new JFrame("JHIN POS — Dashboard");
        frame.setSize(1100, 650);
        frame.setMinimumSize(new Dimension(900, 580));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(15, 0, 30), 0, getHeight(), new Color(5, 0, 15)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setOpaque(false);
        frame.setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildTopBar(), BorderLayout.NORTH);
        root.add(buildContent(), BorderLayout.CENTER);

        startClock();
    }

    // ── SIDEBAR ──────────────────────────────────────────────────────────────

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(25, 0, 50), 0, getHeight(), new Color(15, 0, 30)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(120, 0, 160, 80));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        sidebar.setOpaque(false);
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JPanel logoArea = new JPanel();
        logoArea.setOpaque(false);
        logoArea.setMaximumSize(new Dimension(200, 90));
        logoArea.setMinimumSize(new Dimension(200, 90));
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JLabel logoTitle = new JLabel("JHIN", SwingConstants.CENTER);
        logoTitle.setFont(new Font("Serif", Font.BOLD, 32));
        logoTitle.setForeground(TITLE_COLOR);
        logoTitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel logoSub = new JLabel("POS SYSTEM", SwingConstants.CENTER);
        logoSub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        logoSub.setForeground(new Color(150, 100, 200));
        logoSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(120, 0, 160, 100));
        sep.setMaximumSize(new Dimension(160, 1));

        logoArea.add(logoTitle);
        logoArea.add(logoSub);
        logoArea.add(Box.createVerticalStrut(12));
        logoArea.add(sep);
        sidebar.add(logoArea);
        sidebar.add(Box.createVerticalStrut(10));

        String[][] navItems = {
            {"⬡  Orders",    "ORDERS"},
            {"⬡  Products",  "PRODUCTS"},
            {"⬡  Customers", "CUSTOMERS"},
            {"⬡  Reports",   "REPORTS"},
        };

        for (String[] nav : navItems) {
            sidebar.add(buildNavButton(nav[0], nav[1]));
            sidebar.add(Box.createVerticalStrut(4));
        }

        sidebar.add(Box.createVerticalGlue());

        JPanel userInfo = new JPanel();
        userInfo.setOpaque(false);
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setMaximumSize(new Dimension(200, 60));
        userInfo.setBorder(BorderFactory.createEmptyBorder(0, 20, 10, 0));

        JLabel userLabel = new JLabel("\u25cf  " + currentUser);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        userLabel.setForeground(TITLE_COLOR);

        JLabel roleLabel = new JLabel("   Operator");
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        roleLabel.setForeground(TEXT_DIM);

        userInfo.add(userLabel);
        userInfo.add(roleLabel);
        sidebar.add(userInfo);

        sidebar.add(buildLogoutButton());
        sidebar.add(Box.createVerticalStrut(16));

        return sidebar;
    }

    private JButton buildNavButton(String label, String card) {
        JButton btn = new JButton(label) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(new Color(120, 0, 160, 60));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                    g2.setColor(new Color(180, 80, 255, 120));
                    g2.fillRect(0, 0, 3, getHeight());
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(190, 42));
        btn.setPreferredSize(new Dimension(190, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 22, 0, 0));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TEXT_DIM);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(TEXT_WHITE); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(TEXT_DIM); }
        });
        btn.addActionListener(e -> cardLayout.show(contentPanel, card));
        return btn;
    }

    private JButton buildLogoutButton() {
        JButton btn = new JButton("  \u2192  Logout") {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = new Color(139, 0, 0);
                Color hov  = new Color(200, 30, 30);
                g2.setPaint(new GradientPaint(0,0, getModel().isRollover()?hov:base, 0, getHeight(), base.darker()));
                g2.fillRoundRect(10, 4, getWidth()-20, getHeight()-8, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setMaximumSize(new Dimension(190, 42));
        btn.setPreferredSize(new Dimension(190, 42));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TEXT_WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> confirmLogout());
        return btn;
    }

    // ── TOP BAR ──────────────────────────────────────────────────────────────

    private JPanel buildTopBar() {
        JPanel topBar = new JPanel(new BorderLayout()) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(20, 0, 40));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(120, 0, 160, 60));
                g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        topBar.setOpaque(false);
        topBar.setPreferredSize(new Dimension(0, 52));
        topBar.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        JLabel pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(new Font("Serif", Font.BOLD, 18));
        pageTitle.setForeground(TITLE_COLOR);
        topBar.add(pageTitle, BorderLayout.WEST);

        JPanel rightArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightArea.setOpaque(false);

        dateLabel = new JLabel();
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(TEXT_DIM);

        clockLabel = new JLabel();
        clockLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        clockLabel.setForeground(TITLE_COLOR);

        JButton calBtn = new JButton("\uD83D\uDCC5");
        calBtn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        calBtn.setFocusPainted(false);
        calBtn.setBorderPainted(false);
        calBtn.setContentAreaFilled(false);
        calBtn.setForeground(TITLE_COLOR);
        calBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calBtn.setToolTipText("Open Calendar");
        calBtn.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ calBtn.setForeground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e){ calBtn.setForeground(TITLE_COLOR); }
        });
        calBtn.addActionListener(e -> showCalendar());

        rightArea.add(dateLabel);
        rightArea.add(clockLabel);
        rightArea.add(calBtn);
        topBar.add(rightArea, BorderLayout.EAST);

        return topBar;
    }

    // ── CONTENT PANELS ───────────────────────────────────────────────────────

    private JPanel buildContent() {
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setOpaque(false);

        contentPanel.add(buildWelcomePanel(),  "WELCOME");
        contentPanel.add(buildOrdersPanel(),   "ORDERS");
        contentPanel.add(buildProductsPanel(), "PRODUCTS");
        contentPanel.add(buildCustomersPanel(),"CUSTOMERS");
        contentPanel.add(buildReportsPanel(),  "REPORTS");

        cardLayout.show(contentPanel, "WELCOME");
        return contentPanel;
    }

    private JPanel buildWelcomePanel() {
        JPanel panel = transparentPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0,0,10,0);

        JLabel welcome = new JLabel("Welcome back, " + currentUser + ".");
        welcome.setFont(new Font("Serif", Font.BOLD, 30));
        welcome.setForeground(TITLE_COLOR);
        panel.add(welcome, gbc);

        gbc.gridy++;
        JLabel sub = new JLabel("\u201cThe stage is set. Perfection awaits.\u201d");
        sub.setFont(new Font("Serif", Font.ITALIC, 16));
        sub.setForeground(TEXT_DIM);
        panel.add(sub, gbc);

        gbc.gridy++; gbc.insets = new Insets(30, 0, 0, 0);

        JPanel cards = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 0));
        cards.setOpaque(false);
        cards.add(buildStatCard("Today's Orders", "—", new Color(120,0,160)));
        cards.add(buildStatCard("Total Products", "—", new Color(0,100,160)));
        cards.add(buildStatCard("Customers", "—", new Color(0,130,80)));
        cards.add(buildStatCard("Revenue", "—", new Color(160,100,0)));
        panel.add(cards, gbc);

        gbc.gridy++; gbc.insets = new Insets(22, 0, 0, 0);
        JLabel hint = new JLabel("Use the sidebar to navigate modules.");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(new Color(120, 100, 140));
        panel.add(hint, gbc);

        return panel;
    }

    private JPanel buildStatCard(String title, String value, Color accent) {
        JPanel card = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 80));
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 16, 16);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, getWidth(), 4, 4, 4);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(150, 100));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(new Font("Serif", Font.BOLD, 28));
        valLabel.setForeground(TEXT_WHITE);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(TEXT_DIM);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(valLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(titleLabel);
        return card;
    }

    private JPanel buildOrdersPanel() {
        JPanel panel = transparentPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel title = sectionTitle("Orders");
        panel.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 20));
        center.setOpaque(false);
        JButton openPOS = accentButton("Open POS Terminal");
        openPOS.addActionListener(e -> new Kata().showOrderingSystem());
        center.add(openPOS);
        panel.add(center, BorderLayout.CENTER);

        return panel;
    }

    // ── PRODUCTS PANEL — now uses ProductManagement ──────────────────────────
    private JPanel buildProductsPanel() {
        JPanel panel = transparentPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        ProductManagement pm = new ProductManagement();
        panel.add(pm, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildCustomersPanel() {
        JPanel panel = transparentPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(sectionTitle("Customers"), BorderLayout.NORTH);

        JLabel placeholder = new JLabel("Customer records module — coming soon.");
        placeholder.setForeground(TEXT_DIM);
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        placeholder.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(placeholder, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildReportsPanel() {
        JPanel panel = transparentPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        panel.add(sectionTitle("Reports"), BorderLayout.NORTH);

        JLabel placeholder = new JLabel("Reports & analytics module — coming soon.");
        placeholder.setForeground(TEXT_DIM);
        placeholder.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        placeholder.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(placeholder, BorderLayout.CENTER);
        return panel;
    }

    // ── CLOCK ────────────────────────────────────────────────────────────────

    private void startClock() {
        Timer timer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            clockLabel.setText(now.format(DateTimeFormatter.ofPattern("hh:mm:ss a")));
            dateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEE, MMM dd yyyy", Locale.ENGLISH)));
        });
        timer.setInitialDelay(0);
        timer.start();
    }

    // ── CALENDAR POPUP ───────────────────────────────────────────────────────

    private void showCalendar() {
        JDialog calDialog = new JDialog(frame, "Calendar", true);
        calDialog.setSize(340, 320);
        calDialog.setResizable(false);
        calDialog.setLocationRelativeTo(frame);

        JPanel calPanel = new JPanel(new BorderLayout(0, 0)) {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, new Color(15,0,30), 0, getHeight(), new Color(30,0,55)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        calPanel.setOpaque(false);
        calPanel.setBorder(BorderFactory.createEmptyBorder(10,12,12,12));
        calDialog.setContentPane(calPanel);

        final LocalDate[] current = { LocalDate.now().withDayOfMonth(1) };
        final JPanel[] gridHolder = { null };

        JPanel navRow = new JPanel(new BorderLayout());
        navRow.setOpaque(false);

        JButton prev = ghostBtn("◀");
        JButton next = ghostBtn("▶");
        JLabel monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Serif", Font.BOLD, 16));
        monthLabel.setForeground(TITLE_COLOR);

        navRow.add(prev, BorderLayout.WEST);
        navRow.add(monthLabel, BorderLayout.CENTER);
        navRow.add(next, BorderLayout.EAST);
        calPanel.add(navRow, BorderLayout.NORTH);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setOpaque(false);
        calPanel.add(gridWrapper, BorderLayout.CENTER);

        Runnable renderMonth = () -> {
            monthLabel.setText(current[0].format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));
            if (gridHolder[0] != null) gridWrapper.remove(gridHolder[0]);

            JPanel grid = new JPanel(new GridLayout(0, 7, 4, 4));
            grid.setOpaque(false);
            grid.setBorder(BorderFactory.createEmptyBorder(8,0,0,0));

            String[] days = {"Su","Mo","Tu","We","Th","Fr","Sa"};
            for (String d : days) {
                JLabel dl = new JLabel(d, SwingConstants.CENTER);
                dl.setFont(new Font("Segoe UI", Font.BOLD, 10));
                dl.setForeground(new Color(150,100,200));
                grid.add(dl);
            }

            int startDow = current[0].getDayOfWeek().getValue() % 7;
            for (int i = 0; i < startDow; i++) grid.add(new JLabel());

            int daysInMonth = current[0].lengthOfMonth();
            LocalDate today = LocalDate.now();
            for (int d = 1; d <= daysInMonth; d++) {
                final int day = d;
                JLabel cell = new JLabel(String.valueOf(d), SwingConstants.CENTER) {
                    protected void paintComponent(Graphics g) {
                        if (current[0].withDayOfMonth(day).equals(today)) {
                            Graphics2D g2 = (Graphics2D) g.create();
                            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                            g2.setColor(ACCENT);
                            g2.fillOval(2, 2, getWidth()-4, getHeight()-4);
                            g2.dispose();
                        }
                        super.paintComponent(g);
                    }
                };
                cell.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                boolean isToday = current[0].withDayOfMonth(d).equals(today);
                cell.setForeground(isToday ? Color.WHITE : TEXT_DIM);
                cell.setHorizontalAlignment(SwingConstants.CENTER);
                grid.add(cell);
            }

            gridHolder[0] = grid;
            gridWrapper.add(grid, BorderLayout.CENTER);
            gridWrapper.revalidate();
            gridWrapper.repaint();
        };

        prev.addActionListener(e -> { current[0] = current[0].minusMonths(1); renderMonth.run(); });
        next.addActionListener(e -> { current[0] = current[0].plusMonths(1); renderMonth.run(); });
        renderMonth.run();

        calDialog.setVisible(true);
    }

    private JButton ghostBtn(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TITLE_COLOR);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ btn.setForeground(ACCENT_HOVER); }
            public void mouseExited(MouseEvent e){ btn.setForeground(TITLE_COLOR); }
        });
        return btn;
    }

    // ── LOGOUT ───────────────────────────────────────────────────────────────

    private void confirmLogout() {
        JPanel msg = new JPanel();
        msg.setLayout(new BoxLayout(msg, BoxLayout.Y_AXIS));
        msg.setOpaque(false);

        JLabel line1 = new JLabel("Are you sure you want to log out?");
        line1.setFont(new Font("Serif", Font.BOLD, 15));
        line1.setForeground(TITLE_COLOR);
        line1.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel line2 = new JLabel("Your session will be cleared.");
        line2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        line2.setForeground(TEXT_DIM);
        line2.setAlignmentX(Component.CENTER_ALIGNMENT);

        msg.add(line1);
        msg.add(Box.createVerticalStrut(6));
        msg.add(line2);

        int result = JOptionPane.showConfirmDialog(
            frame, msg,
            "THE FOURTH ACT — Logout",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.YES_OPTION) {
            currentUser = null;
            frame.dispose();
            EventQueue.invokeLater(() -> {
                try {
                    Talon window = new Talon();
                    window.frame.setVisible(true);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            });
        }
    }

    // ── HELPERS ──────────────────────────────────────────────────────────────

    private JPanel transparentPanel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private JLabel sectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Serif", Font.BOLD, 22));
        lbl.setForeground(TITLE_COLOR);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        return lbl;
    }

    private JButton accentButton(String text) {
        JButton btn = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = ACCENT, hov = ACCENT_HOVER;
                g2.setPaint(new GradientPaint(0,0, getModel().isRollover()?hov:base, 0, getHeight(), base.darker()));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(255,255,255,30));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setPreferredSize(new Dimension(180, 36));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(TEXT_WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}
