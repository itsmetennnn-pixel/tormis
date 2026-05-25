package jhin;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Login {

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new Login().showLogin());
    }

    private JFrame frame;
    private JTextField userField;
    private JPasswordField passField;

    private void showLogin() {

        frame = new JFrame("JHIN POS Login");
        frame.setSize(420, 280);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(null);

        JLabel title = new JLabel("ADMIN LOGIN");
        title.setBounds(150, 20, 200, 30);
        title.setFont(new Font("Serif", Font.BOLD, 18));
        frame.add(title);

        JLabel u = new JLabel("Username:");
        u.setBounds(60, 70, 100, 25);
        frame.add(u);

        userField = new JTextField();
        userField.setBounds(150, 70, 180, 25);
        frame.add(userField);

        JLabel p = new JLabel("Password:");
        p.setBounds(60, 110, 100, 25);
        frame.add(p);

        passField = new JPasswordField();
        passField.setBounds(150, 110, 180, 25);
        frame.add(passField);

        JButton loginBtn = new JButton("Login");
        loginBtn.setBounds(150, 160, 100, 30);
        frame.add(loginBtn);

        loginBtn.addActionListener(e -> authenticate());

        frame.setVisible(true);
    }

    private void authenticate() {

        String username = userField.getText().trim();
        String password = new String(passField.getPassword()).trim();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT role FROM admins WHERE username=? AND password=?")) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                frame.dispose();
                Dashboard.open(username);

            } else {
                JOptionPane.showMessageDialog(frame,
                        "Invalid credentials");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }
}