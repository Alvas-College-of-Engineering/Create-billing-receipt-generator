package com.billing.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

/**
 * DBSetup - Standalone utility to initialize the billing_db schema.
 * Run this once before starting the main application.
 * Usage: java -cp <jar> com.billing.database.DBSetup [host] [port] [user] [password]
 */
public class DBSetup {
    public static void main(String[] args) throws Exception {
        String host = args.length > 0 ? args[0] : "localhost";
        String port = args.length > 1 ? args[1] : "3306";
        String user = args.length > 2 ? args[2] : "root";
        String pass = args.length > 3 ? args[3] : "";

        String url = "jdbc:mysql://" + host + ":" + port + "?allowPublicKeyRetrieval=true&useSSL=false";
        System.out.println("Connecting to MySQL at " + host + ":" + port + " as " + user + "...");

        Class.forName("com.mysql.cj.jdbc.Driver");
        try (Connection conn = DriverManager.getConnection(url, user, pass);
             Statement st = conn.createStatement()) {

            System.out.println("Connected! Setting up schema...");

            st.execute("CREATE DATABASE IF NOT EXISTS billing_db");
            st.execute("USE billing_db");

            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                       "id INT AUTO_INCREMENT PRIMARY KEY," +
                       "username VARCHAR(50) UNIQUE NOT NULL," +
                       "password VARCHAR(255) NOT NULL," +
                       "role VARCHAR(20) DEFAULT 'ADMIN')");

            st.execute("INSERT IGNORE INTO users (username, password, role) VALUES ('admin','admin123','ADMIN')");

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

            // Insert sample data
            st.execute("INSERT IGNORE INTO customers (id, name, mobile, email) VALUES " +
                       "(1,'John Doe','9876543210','john@example.com')," +
                       "(2,'Jane Smith','8765432109','jane@example.com')");

            st.execute("INSERT IGNORE INTO bills (id, receipt_no, customer_id, subtotal, tax_amount, discount_amount, grand_total) VALUES " +
                       "(1,'REC-DEMO001',1,2000.00,360.00,100.00,2260.00)," +
                       "(2,'REC-DEMO002',2,5000.00,900.00,250.00,5650.00)");

            st.execute("INSERT IGNORE INTO bill_items (bill_id, product_name, quantity, price, tax_percent, discount_percent, total) VALUES " +
                       "(1,'General Consultation',1,1000.00,18.0,5.0,1130.00)," +
                       "(1,'Blood Test',1,1000.00,18.0,5.0,1130.00)," +
                       "(2,'X-Ray Scan',2,2000.00,18.0,5.0,4520.00)," +
                       "(2,'MRI Report',1,1000.00,18.0,5.0,1130.00)");

            System.out.println("SUCCESS! billing_db schema created with sample data.");
            System.out.println("Login credentials: admin / admin123");

            // Also update DatabaseConnection to use the provided password
            System.out.println("\nNOTE: Update DatabaseConnection.java PASSWORD field to: " + pass);
        }
    }
}
