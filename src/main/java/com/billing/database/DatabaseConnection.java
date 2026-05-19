package com.billing.database;

import javax.swing.*;
import java.sql.*;
import java.util.prefs.Preferences;

/**
 * DatabaseConnection - Centralized JDBC connection manager.
 * Stores credentials in Java Preferences so user only needs to enter them once.
 * Demonstrates: Encapsulation, static factory pattern, exception handling.
 */
public class DatabaseConnection {

    // These can be overridden at runtime via the setup dialog
    private static String HOST = "localhost";
    private static String PORT = "3306";
    private static String DB = "billing_db";
    private static String USER = "root";
    private static String PASSWORD = ""; // Will be loaded from Preferences

    private static final String PREF_NODE = "com/billing/db";
    private static final Preferences prefs = Preferences.userRoot().node(PREF_NODE);

    static {
        // Load saved password from OS preferences
        USER = prefs.get("db_user", USER);
        PASSWORD = prefs.get("db_password", PASSWORD);
        HOST = prefs.get("db_host", HOST);
        PORT = prefs.get("db_port", PORT);
    }

    /**
     * Returns a live JDBC connection. If connection fails, prompts the user
     * to enter credentials via a dialog and retries once.
     */
    public static Connection getConnection() throws SQLException {
        try {
            return createConnection();
        } catch (SQLException e) {
            // Show setup dialog and retry
            if (showSetupDialog()) {
                return createConnection();
            }
            throw e;
        }
    }

    private static Connection createConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found.", e);
        }
        String url = String.format(
                "jdbc:mysql://%s:%s/%s?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Kolkata",
                HOST, PORT, DB);
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    /**
     * Shows a credentials dialog so the user can enter their MySQL password.
     * Saves credentials to OS preferences for future sessions.
     * 
     * @return true if user clicked OK, false if cancelled
     */
    public static boolean showSetupDialog() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField fHost = new JTextField(HOST, 16);
        JTextField fPort = new JTextField(PORT, 6);
        JTextField fDB = new JTextField(DB, 16);
        JTextField fUser = new JTextField(USER, 16);
        JPasswordField fPwd = new JPasswordField(16);
        fPwd.setText(PASSWORD);

        panel.add(new JLabel("MySQL Host:"));
        panel.add(fHost);
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel("Port:"));
        panel.add(fPort);
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel("Database:"));
        panel.add(fDB);
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel("Username:"));
        panel.add(fUser);
        panel.add(Box.createVerticalStrut(4));
        panel.add(new JLabel("Password:"));
        panel.add(fPwd);

        int result = JOptionPane.showConfirmDialog(null, panel,
                "MySQL Connection Setup", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            HOST = fHost.getText().trim();
            PORT = fPort.getText().trim();
            DB = fDB.getText().trim();
            USER = fUser.getText().trim();
            PASSWORD = new String(fPwd.getPassword());

            // Persist for next session
            prefs.put("db_host", HOST);
            prefs.put("db_port", PORT);
            prefs.put("db_user", USER);
            prefs.put("db_password", PASSWORD);

            // Auto-create schema if needed
            autoSetupSchema();
            return true;
        }
        return false;
    }

    /**
     * Creates the billing_db schema and default tables if they don't exist.
     * Called automatically after a successful credential entry.
     */
    private static void autoSetupSchema() {
        String baseUrl = String.format(
                "jdbc:mysql://%s:%s?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=Asia/Kolkata",
                HOST, PORT);
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(baseUrl, USER, PASSWORD);
                    Statement st = conn.createStatement()) {

                st.execute("CREATE DATABASE IF NOT EXISTS billing_db");
                st.execute("USE billing_db");

                st.execute("CREATE TABLE IF NOT EXISTS users (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "username VARCHAR(50) UNIQUE NOT NULL," +
                        "password VARCHAR(255) NOT NULL," +
                        "role VARCHAR(20) DEFAULT 'ADMIN')");

                st.execute("INSERT IGNORE INTO users (username,password,role) VALUES ('admin','admin123','ADMIN')");

                st.execute("CREATE TABLE IF NOT EXISTS customers (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "name VARCHAR(100) NOT NULL," +
                        "mobile VARCHAR(15) NOT NULL," +
                        "email VARCHAR(100))");

                st.execute("CREATE TABLE IF NOT EXISTS bills (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "receipt_no VARCHAR(50) UNIQUE NOT NULL," +
                        "customer_id INT," +
                        "date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                        "subtotal DECIMAL(10,2)," +
                        "tax_amount DECIMAL(10,2)," +
                        "discount_amount DECIMAL(10,2)," +
                        "grand_total DECIMAL(10,2)," +
                        "FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE)");

                st.execute("CREATE TABLE IF NOT EXISTS bill_items (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY," +
                        "bill_id INT," +
                        "product_name VARCHAR(100) NOT NULL," +
                        "quantity INT NOT NULL," +
                        "price DECIMAL(10,2) NOT NULL," +
                        "tax_percent DECIMAL(5,2) DEFAULT 0," +
                        "discount_percent DECIMAL(5,2) DEFAULT 0," +
                        "total DECIMAL(10,2) NOT NULL," +
                        "FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE)");

                // Insert demo data
                st.execute("INSERT IGNORE INTO customers (id,name,mobile,email) VALUES " +
                        "(1,'John Doe','9876543210','john@example.com')," +
                        "(2,'Jane Smith','8765432109','jane@example.com')");

                st.execute(
                        "INSERT IGNORE INTO bills (id,receipt_no,customer_id,subtotal,tax_amount,discount_amount,grand_total) VALUES "
                                +
                                "(1,'REC-DEMO001',1,2000.00,360.00,100.00,2260.00)," +
                                "(2,'REC-DEMO002',2,5000.00,900.00,250.00,5650.00)");

                st.execute(
                        "INSERT IGNORE INTO bill_items (bill_id,product_name,quantity,price,tax_percent,discount_percent,total) VALUES "
                                +
                                "(1,'General Consultation',1,1000.00,18.0,5.0,1130.00)," +
                                "(1,'Blood Test',1,1000.00,18.0,5.0,1130.00)," +
                                "(2,'X-Ray Scan',2,2000.00,18.0,5.0,4520.00)," +
                                "(2,'MRI Report',1,1000.00,18.0,5.0,1130.00)");

                JOptionPane.showMessageDialog(null,
                        "Database 'billing_db' initialized successfully!\nSample data inserted.\nDefault login: admin / admin123",
                        "Setup Complete", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "Schema setup failed: " + e.getMessage(), "Setup Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
