package com.billing.util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import java.awt.*;

/**
 * UIUtils - Centralized UI helper methods for consistent styling.
 */
public class UIUtils {

    /**
     * Applies consistent button styling that works with FlatLaf.
     * Forces opaque rendering so background color shows correctly.
     */
    public static void styleButton(JButton button, Color bg, Color fg) {
        button.setBackground(bg);
        button.setForeground(fg);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);                                       // Required for FlatLaf
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width + 20, 34));
        // FlatLaf override — force solid background
        button.putClientProperty("JButton.buttonType", "roundRect");
    }

    /** Convenience: style + fixed width */
    public static void styleButton(JButton button, Color bg, Color fg, int width) {
        styleButton(button, bg, fg);
        button.setPreferredSize(new Dimension(width, 34));
    }

    public static void setDarkMode(boolean isDark, Component root) {
        try {
            UIManager.setLookAndFeel(isDark ? new FlatDarkLaf() : new FlatLightLaf());
            SwingUtilities.updateComponentTreeUI(root);
        } catch (UnsupportedLookAndFeelException e) { e.printStackTrace(); }
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
