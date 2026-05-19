CREATE DATABASE IF NOT EXISTS billing_db;
USE billing_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) DEFAULT 'ADMIN'
);

-- Insert default admin
INSERT IGNORE INTO users (username, password) VALUES ('admin', 'admin123');

CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mobile VARCHAR(15) NOT NULL,
    email VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS bills (
    id INT AUTO_INCREMENT PRIMARY KEY,
    receipt_no VARCHAR(50) UNIQUE NOT NULL,
    customer_id INT,
    date DATETIME DEFAULT CURRENT_TIMESTAMP,
    subtotal DECIMAL(10, 2),
    tax_amount DECIMAL(10, 2),
    discount_amount DECIMAL(10, 2),
    grand_total DECIMAL(10, 2),
    FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bill_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    bill_id INT,
    product_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    tax_percent DECIMAL(5, 2) DEFAULT 0,
    discount_percent DECIMAL(5, 2) DEFAULT 0,
    total DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (bill_id) REFERENCES bills(id) ON DELETE CASCADE
);

-- Sample Data (Dummy Data generation)
INSERT INTO customers (name, mobile, email) VALUES 
('John Doe', '1234567890', 'john@example.com'),
('Jane Smith', '0987654321', 'jane@example.com');

INSERT INTO bills (receipt_no, customer_id, subtotal, tax_amount, discount_amount, grand_total) VALUES 
('REC-1001', 1, 1000.00, 180.00, 50.00, 1130.00),
('REC-1002', 2, 2000.00, 360.00, 100.00, 2260.00);

INSERT INTO bill_items (bill_id, product_name, quantity, price, tax_percent, discount_percent, total) VALUES 
(1, 'Consultation', 1, 500.00, 18.00, 5.00, 565.00),
(1, 'Blood Test', 1, 500.00, 18.00, 5.00, 565.00),
(2, 'X-Ray', 2, 1000.00, 18.00, 5.00, 2260.00);
