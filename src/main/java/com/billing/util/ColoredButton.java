package com.billing.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ColoredButton - A JButton that ALWAYS shows text regardless of Look & Feel.
 * Overrides paintComponent to draw its own background + text,
 * bypassing FlatLaf's button rendering pipeline entirely.
 */
public class ColoredButton extends JButton {

    private final Color bgColor;
    private final Color hoverColor;

    public ColoredButton(String text, Color bg) {
        super(text);
        this.bgColor    = bg;
        this.hoverColor = bg.darker();

        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setFocusPainted(false);
        setContentAreaFilled(false);   // Let paintComponent handle the fill
        setBorderPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fill background
        Color fill = getModel().isPressed() ? hoverColor.darker()
                   : getModel().isRollover() ? hoverColor
                   : bgColor;
        g2.setColor(fill);
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));

        // Draw centered text manually — always WHITE
        g2.setColor(Color.WHITE);
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth()  - fm.stringWidth(getText())) / 2;
        int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
        g2.drawString(getText(), textX, textY);
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        int w = fm.stringWidth(getText()) + 32;
        return new Dimension(Math.max(w, 110), 34);
    }
}
