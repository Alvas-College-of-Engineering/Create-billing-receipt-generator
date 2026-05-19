package com.billing.util;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * ClickLabel - A JLabel that behaves like a button.
 * Uses JLabel (which FlatLaf never overrides) to guarantee
 * that background color and white text are ALWAYS visible.
 */
public class ClickLabel extends JLabel {

    private final Color normalBg;
    private final Color hoverBg;
    private Runnable onClick;

    public ClickLabel(String text, Color bg) {
        super(text, SwingConstants.CENTER);
        this.normalBg = bg;
        this.hoverBg  = bg.darker();

        setOpaque(true);
        setBackground(normalBg);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 13));
        setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { if (onClick != null) onClick.run(); }
            @Override public void mouseEntered(MouseEvent e) { setBackground(hoverBg); }
            @Override public void mouseExited(MouseEvent e)  { setBackground(normalBg); }
            @Override public void mousePressed(MouseEvent e) { setBackground(hoverBg.darker()); }
            @Override public void mouseReleased(MouseEvent e){ setBackground(hoverBg); }
        });
    }

    public ClickLabel onClick(Runnable action) {
        this.onClick = action;
        return this;
    }

    @Override
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width + 10, 36);
    }
}
