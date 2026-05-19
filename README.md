# Billing Receipt Generator

A complete, end-to-end Java Swing desktop application designed for generating professional billing receipts. It utilizes Maven for dependency management, MySQL for the database, FlatLaf for a modern GUI (with dark mode), and iText for PDF generation.

## Features
- **Admin Login**: Secure login with MySQL validation.
- **Modern Dashboard**: Responsive layout with CardLayout, Sidebar, and FlatLaf Look and Feel.
- **Dark Mode Toggle**: Instantly switch between Light and Dark themes.
- **Create Bill Module**: 
  - Dynamic JTable for items.
  - Auto-calculation of subtotal, tax, discount, and grand total.
  - GST invoice style formatting.
- **Receipt Generation**: 
  - Exports a professional PDF receipt.
  - Includes an auto-generated QR Code on the receipt.
- **Database Storage**: Uses MySQL to store customers, bills, and bill_items.
- **Search & History**: View past bills and search by receipt number or customer name.
- **Analytics Dashboard**: JFreeChart integration showing daily sales.
- **Bonus Features included**: QR Code, PDF Export, Dark Mode, Analytics Chart, Splash Screen.

## Tech Stack
- **Language**: Java 11+
- **GUI Framework**: Java Swing + FlatLaf
- **Database**: MySQL 8+
- **Build Tool**: Maven
- **Libraries**:
  - `mysql-connector-java`: Database connection
  - `itextpdf`: PDF generation
  - `jfreechart`: Analytics Charts
  - `zxing`: QR code generation
  - `flatlaf`: Modern Look and Feel

## Setup Instructions

1. **Database Setup**:
   - Install MySQL Server.
   - Open MySQL Workbench or Command Line.
   - Run the script located in `database.sql` to create the database schema, tables, and insert dummy data.
   - If your MySQL root password is not `root`, update the password in `src/main/java/com/billing/database/DatabaseConnection.java`.

2. **Project Setup (IntelliJ IDEA / Eclipse)**:
   - Open the project folder `BillingReceiptGenerator` as a Maven Project.
   - Let Maven download all dependencies automatically.

3. **Running the Application**:
   - Run the `Main.java` class located in `com.billing.Main`.
   - The Splash screen will appear, followed by the Login page.
   - Default Login credentials:
     - **Username**: `admin`
     - **Password**: `admin123`

4. **Generating Executable JAR**:
   - Run `mvn clean package`.
   - The executable `jar-with-dependencies` will be created in the `target/` directory.

## Folder Structure
- `src/main/java/com/billing`
  - `Main.java` (Entry point)
  - `ui/` (Swing GUI panels and frames)
  - `model/` (POJO classes: User, Customer, Bill, BillItem)
  - `database/` (JDBC connection)
  - `service/` (PDF generation service)
  - `util/` (UI styling and helper methods)
- `database.sql` (MySQL schema + dummy data)
- `pom.xml` (Maven configuration)

## Output & Deliverables
- Fully functional source code
- SQL Script
- Auto-saving PDF outputs

Developed for college mini-project submission with clean OOP architecture.
