package com.billing.ui;

import javax.swing.*;
import java.awt.*;

/**
 * SplashScreen - Shown on startup for 2.5 seconds before the login page appears.
 */
public class SplashScreen extends JWindow {

    public void showSplashAndMain() {
        // Use a BorderLayout so CENTER/SOUTH placements work correctly
        getContentPane().setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(30, 42, 58));

        int width = 500;
        int height = 320;
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setBounds((screen.width - width) / 2, (screen.height - height) / 2, width, height);

        // ----- Header -----
        JLabel lblIcon = new JLabel("🧾", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcon.setForeground(Color.WHITE);

        JLabel lblTitle = new JLabel("Billing Receipt Generator", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblTitle.setForeground(new Color(41, 182, 246));

        JLabel lblSubtitle = new JLabel("Professional Invoicing System", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblSubtitle.setForeground(new Color(160, 180, 200));

        JPanel centerPanel = new JPanel();
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 20, 20));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        centerPanel.add(lblIcon);
        centerPanel.add(Box.createVerticalStrut(10));
        centerPanel.add(lblTitle);
        centerPanel.add(Box.createVerticalStrut(6));
        centerPanel.add(lblSubtitle);

        // ----- Progress bar -----
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setString("Loading application...");
        progressBar.setPreferredSize(new Dimension(500, 30));
        progressBar.setForeground(new Color(41, 182, 246));
        progressBar.setBackground(new Color(50, 65, 85));

        getContentPane().add(centerPanel, BorderLayout.CENTER);
        getContentPane().add(progressBar, BorderLayout.SOUTH);

        setVisible(true);

        // Animate progress bar
        for (int i = 0; i <= 100; i++) {
            try {
                final int val = i;
                SwingUtilities.invokeLater(() -> progressBar.setValue(val));
                Thread.sleep(20);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }

        setVisible(false);
        dispose();

        // Open login on the EDT
        SwingUtilities.invokeLater(() -> {
            LoginPage login = new LoginPage();
            login.setVisible(true);
        });
    }
}
