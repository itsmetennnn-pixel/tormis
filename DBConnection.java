package jhin;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DBConnection {

    private static final String HOST     = "localhost";
    private static final int    PORT     = 3306;
    private static final String DATABASE = "jhin_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    private static final String URL =
            "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            return conn;
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "MySQL Driver not found!\n" +
                "Add mysql-connector-j.jar to your Build Path in Eclipse.\n\n" +
                "Details: " + e.getMessage(),
                "Driver Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return null;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Cannot connect to database!\n\n" +
                "Check:\n" +
                "  1. MySQL is running\n" +
                "  2. Database 'jhin_db' exists\n" +
                "  3. Password is correct\n\n" +
                "Error: " + e.getMessage(),
                "Connection Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return null;
        }
    }

    // Run this main() first to test your connection before launching Talon
    public static void main(String[] args) {
        System.out.println("Testing connection to: " + URL);
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("SUCCESS — Connected to jhin_db");
            try { conn.close(); } catch (SQLException e) { e.printStackTrace(); }
        } else {
            System.out.println("FAILED — See error above.");
        }
    }
}