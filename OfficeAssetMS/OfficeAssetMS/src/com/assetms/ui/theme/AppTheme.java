package com.assetms.ui.theme;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class AppTheme {
    public static final Color PRIMARY     = new Color(25, 42, 86);
    public static final Color ACCENT      = new Color(52, 152, 219);
    public static final Color SUCCESS     = new Color(39, 174, 96);
    public static final Color DANGER      = new Color(231, 76, 60);
    public static final Color WARNING     = new Color(243, 156, 18);
    public static final Color LIGHT_BG    = new Color(245, 247, 250);
    public static final Color CARD_BG     = Color.WHITE;
    public static final Color SIDEBAR_BG  = new Color(18, 30, 63);
    public static final Color SIDEBAR_HOV = new Color(52, 73, 120);
    public static final Color SIDEBAR_SEL = new Color(52, 152, 219);
    public static final Color TEXT_DARK   = new Color(30, 30, 50);
    public static final Color TEXT_MUTED  = new Color(120, 130, 150);

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_BODY  = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD  = new Font("Segoe UI", Font.BOLD, 13);

    public static JTextField createStyledTextField() {
        JTextField f = new JTextField();
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 210, 220), 1, true),
            new EmptyBorder(6, 10, 6, 10)
        ));
        f.setBackground(Color.WHITE);
        return f;
    }

    public static JComboBox<String> createStyledCombo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(FONT_BODY);
        c.setBackground(Color.WHITE);
        c.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 210, 220), 1, true),
            new EmptyBorder(2, 6, 2, 6)
        ));
        return c;
    }

    public static JButton createActionButton(String text, Color color) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(color.darker());
                else if (getModel().isRollover()) g2.setColor(color.brighter());
                else g2.setColor(color);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        b.setFont(FONT_BOLD);
        b.setForeground(Color.WHITE);
        b.setPreferredSize(new Dimension(110, 34));
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_DARK);
        return l;
    }

    public static JPanel createCard() {
        JPanel p = new JPanel();
        p.setBackground(CARD_BG);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 226, 234), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));
        return p;
    }
}
