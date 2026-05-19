package com.billing.ui;

import com.billing.database.DatabaseConnection;
import com.billing.util.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * LoginPage - Admin login window with MySQL credential validation.
 * Dark-themed, professional layout.
 */
public class LoginPage extends JFrame {

    private JTextField    txtUsername;
    private JPasswordField txtPassword;

    public LoginPage() {
        setTitle("Billing Receipt Generator - Login");
        setSize(460, 500);
        setMinimumSize(new Dimension(400, 450));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        // Root panel with dark background
        JPanel root = new JPanel();
        root.setBackground(new Color(22, 33, 48));
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        // Inner card panel (fixed width, auto height)
        JPanel card = new JPanel();
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 50, 30, 50));

        // ── Icon ──
        JLabel lblIcon = new JLabel("\uD83E\uDDFE", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblIcon);
        card.add(Box.createVerticalStrut(10));

        // ── Title ──
        JLabel lblTitle = new JLabel("Admin Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(41, 182, 246));
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblTitle);
        card.add(Box.createVerticalStrut(4));

        // ── Subtitle ──
        JLabel lblSub = new JLabel("Billing Receipt Generator", SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblSub.setForeground(new Color(120, 140, 160));
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblSub);
        card.add(Box.createVerticalStrut(28));

        // ── Username ──
        card.add(fieldLabel("Username"));
        card.add(Box.createVerticalStrut(5));
        txtUsername = styledTextField();
        txtUsername.setText("admin");
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(14));

        // ── Password ──
        card.add(fieldLabel("Password"));
        card.add(Box.createVerticalStrut(5));
        txtPassword = new JPasswordField();
        styleField(txtPassword);
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(24));

        // ── Login Button ──
        JButton btnLogin = new JButton("Login  →");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnLogin.setBackground(new Color(41, 182, 246));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(360, 44));
        btnLogin.setPreferredSize(new Dimension(360, 44));
        btnLogin.addActionListener(e -> login());
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(12));

        // ── Hint ──
        JLabel lblHint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblHint.setForeground(new Color(90, 110, 130));
        lblHint.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(lblHint);

        root.add(card);
        getRootPane().setDefaultButton(btnLogin);
    }

    private JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(160, 180, 200));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField styledTextField() {
        JTextField tf = new JTextField();
        styleField(tf);
        return tf;
    }

    private void styleField(JTextField tf) {
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tf.setBackground(new Color(38, 52, 70));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(55, 75, 100), 1),
                BorderFactory.createEmptyBorder(7, 12, 7, 12)));
        tf.setMaximumSize(new Dimension(360, 40));
        tf.setPreferredSize(new Dimension(360, 40));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    /**
     * Validates credentials against the MySQL users table.
     * On DB failure, triggers the connection setup dialog automatically.
     */
    private void login() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            UIUtils.showError(this, "Please enter both username and password.");
            return;
        }

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 "SELECT id, username, role FROM users WHERE username = ? AND password = ?")) {

            ps.setString(1, user);
            ps.setString(2, pass);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Dashboard dashboard = new Dashboard(rs.getString("username"), rs.getString("role"));
                    dashboard.setVisible(true);
                    this.dispose();
                } else {
                    UIUtils.showError(this, "Invalid username or password.\nDefault login: admin / admin123");
                    txtPassword.setText("");
                    txtPassword.requestFocus();
                }
            }
        } catch (Exception ex) {
            UIUtils.showError(this, "Login failed: " + ex.getMessage() +
                "\n\nMake sure MySQL is running and credentials are correct.\n" +
                "The connection setup dialog will appear on next attempt.");
            ex.printStackTrace();
        }
    }
}
