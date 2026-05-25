package jhin;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

public class Talon {

    JFrame frame;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JCheckBox showPassword;

    private int attempts = 0;

    private static final Color BASE = new Color(120, 0, 160);
    private static final Color HOVER = new Color(180, 80, 255);
    private static final Color TITLE_COLOR = new Color(200, 120, 255);
    private static final Color DIALOG_BG = new Color(10, 0, 20);

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                Talon window = new Talon();
                window.frame.setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public Talon() { initialize(); }

    private void initialize() {
        frame = new JFrame();
        frame.setTitle("LOG IN NI KENT (JHIN)");
        frame.setBounds(100, 100, 420, 390);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 0, 30),
                        0, getHeight(), new Color(80, 0, 120));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        frame.setContentPane(panel);
        panel.setLayout(null);

        JLabel title = new JLabel("THE FOURTH ACT");
        title.setBounds(120, 10, 250, 30);
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(TITLE_COLOR);
        panel.add(title);

        JLabel lblUser = new JLabel("Identity:");
        lblUser.setBounds(40, 60, 100, 25);
        lblUser.setForeground(Color.WHITE);
        panel.add(lblUser);

        usernameField = createTextField(140, 60, 220, 25, panel);

        JLabel lblPass = new JLabel("Passcode:");
        lblPass.setBounds(40, 100, 100, 25);
        lblPass.setForeground(Color.WHITE);
        panel.add(lblPass);

        passwordField = new JPasswordField();
        passwordField.setBounds(140, 100, 220, 25);
        panel.add(passwordField);

        showPassword = new JCheckBox("Mask Off");
        showPassword.setBounds(140, 130, 100, 20);
        showPassword.setForeground(Color.WHITE);
        showPassword.setOpaque(false);
        panel.add(showPassword);

        setupShowPassword(showPassword, passwordField);

        JButton btnLogin = createButton("Enter the Act", 120, 160, 160, 30, panel);
        JButton btnReset = createButton("Reset Memory", 120, 200, 160, 25, panel);
        JButton btnRegister = createButton("Create New Identity", 100, 235, 200, 25, panel);
        JButton btnResetPassword = createButton("Reset Passcode", 120, 270, 160, 25, panel);

        btnLogin.addActionListener(e -> loginAction(btnLogin));
        btnReset.addActionListener(e -> resetAction());
        btnRegister.addActionListener(e -> registerAction());
        btnResetPassword.addActionListener(e -> openResetDialog());
    }

    private JTextField createTextField(int x, int y, int w, int h, JPanel panel) {
        JTextField field = new JTextField();
        field.setBounds(x, y, w, h);
        panel.add(field);
        return field;
    }

    private void setupShowPassword(JCheckBox box, JPasswordField... fields) {
        box.addActionListener(e -> {
            char echo = box.isSelected() ? (char)0 : '\u2022';
            for (JPasswordField f : fields) f.setEchoChar(echo);
        });
    }

    private JButton createButton(String text, int x, int y, int w, int h, JPanel panel) {
        JButton btn = new JButton(text);
        btn.setBounds(x, y, w, h);
        styleButton(btn);
        panel.add(btn);
        return btn;
    }

    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(new Color(230, 200, 255)); }
            public void mouseExited(MouseEvent e) { btn.setForeground(Color.WHITE); }
        });

        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                int w = c.getWidth(), h = c.getHeight();
                ButtonModel model = ((JButton)c).getModel();
                Color start = BASE, end = BASE.brighter();
                if (model.isRollover()) start = HOVER;
                if (model.isPressed()) { start = BASE.darker(); end = BASE.darker(); }
                g2.setPaint(new GradientPaint(0,0,start,0,h,end));
                g2.fillRoundRect(0,0,w,h,20,20);
                g2.setColor(new Color(255,255,255,40));
                g2.drawRoundRect(0,0,w-1,h-1,20,20);
                g2.dispose();
                super.paint(g,c);
            }
        });
    }

    private void loginAction(JButton btnLogin) {
        String username = usernameField.getText();
        String password = new String(passwordField.getPassword());
        if (authenticate(username, password)) {
            JOptionPane.showMessageDialog(frame, "The Stage is Yours");
            frame.dispose();
            Dashboard.open(username);
        } else {
            attempts++;
            if (attempts <= 3) JOptionPane.showMessageDialog(frame, attempts + "!");
            else { JOptionPane.showMessageDialog(frame, "4! The curtain falls."); btnLogin.setEnabled(false); }
        }
    }

    private boolean authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return false;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(frame, "Database error during login.");
            return false;
        }
    }

    private void registerAction() {
        JTextField newUser = new JTextField();
        JPasswordField newPass = new JPasswordField();
        JPasswordField confirmPass = new JPasswordField();
        JCheckBox showNewPass = new JCheckBox("Mask Off");
        JCheckBox showConfirmPass = new JCheckBox("Mask Off");
        showNewPass.setForeground(Color.LIGHT_GRAY); showNewPass.setOpaque(false);
        showConfirmPass.setForeground(Color.LIGHT_GRAY); showConfirmPass.setOpaque(false);
        setupShowPassword(showNewPass, newPass);
        setupShowPassword(showConfirmPass, confirmPass);
        Object[] fields = {"New Identity:", newUser, "New Passcode:", newPass, "Confirm Passcode:", confirmPass, showNewPass, showConfirmPass};
        int option = JOptionPane.showConfirmDialog(frame, fields, "A new act begins", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            String newIdentity = newUser.getText();
            String newPassword = new String(newPass.getPassword());
            String confirmPassword = new String(confirmPass.getPassword());
            if (!newPassword.equals(confirmPassword)) { JOptionPane.showMessageDialog(frame, "The passcodes do not match."); return; }
            registerUser(newIdentity, newPassword);
        }
    }

    private void registerUser(String username, String password) {
        String sql = "INSERT INTO users(username,password) VALUES(?,?)";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.executeUpdate();
                JOptionPane.showMessageDialog(frame, "A new performance has been written...");
            }
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(frame, "Username already exists or DB error."); }
    }

    private void resetAction() {
        usernameField.setText(""); passwordField.setText(""); showPassword.setSelected(false); passwordField.setEchoChar('\u2022');
        JOptionPane.showMessageDialog(frame, "The script is rewritten.");
    }

    private void openResetDialog() {
        JPanel dialogPanel = new JPanel();
        dialogPanel.setLayout(new GridBagLayout());
        dialogPanel.setBackground(DIALOG_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6); gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel identityLabel = new JLabel("Identity of the Performer"); identityLabel.setForeground(TITLE_COLOR);
        JTextField userCheck = new JTextField(15);
        JPasswordField newPass = new JPasswordField(15);
        JPasswordField confirmPass = new JPasswordField(15);
        JLabel passLabel = new JLabel("First Stroke of the Script"); passLabel.setForeground(TITLE_COLOR);
        JLabel confirmLabel = new JLabel("Second Stroke (Confirmation)"); confirmLabel.setForeground(TITLE_COLOR);
        JCheckBox showPass = new JCheckBox("Mask Off"); showPass.setForeground(Color.LIGHT_GRAY); showPass.setOpaque(false);
        setupShowPassword(showPass, newPass, confirmPass);

        gbc.gridx = 0; gbc.gridy = 0; dialogPanel.add(identityLabel, gbc);
        gbc.gridy++; dialogPanel.add(userCheck, gbc);
        gbc.gridy++; dialogPanel.add(passLabel, gbc);
        gbc.gridy++; dialogPanel.add(newPass, gbc);
        gbc.gridy++; dialogPanel.add(confirmLabel, gbc);
        gbc.gridy++; dialogPanel.add(confirmPass, gbc);
        gbc.gridy++; dialogPanel.add(showPass, gbc);

        int option = JOptionPane.showConfirmDialog(frame, dialogPanel, "THE FOURTH ACT: Rewrite the Passcode", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (option == JOptionPane.OK_OPTION) {
            String user = userCheck.getText();
            String pass1 = new String(newPass.getPassword());
            String pass2 = new String(confirmPass.getPassword());
            if (!pass1.equals(pass2)) { JOptionPane.showMessageDialog(frame, "The script is not in harmony."); return; }
            resetPassword(user, pass1);
        }
    }

    private void resetPassword(String username, String newPassword) {
        String sql = "UPDATE users SET password=? WHERE username=?";
        try (Connection conn = DBConnection.getConnection()) {
            if (conn == null) return;
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, newPassword);
                stmt.setString(2, username);
                int updated = stmt.executeUpdate();
                if (updated > 0) JOptionPane.showMessageDialog(frame, "A new act is written in silence.");
                else JOptionPane.showMessageDialog(frame, "Imposter, REJECTED");
            }
        } catch (SQLException e) { e.printStackTrace(); JOptionPane.showMessageDialog(frame, "Database error during password reset."); }
    }
}
