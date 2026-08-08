package com.assetms.ui.components;

import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class StatCard extends JPanel {
    private JLabel numberLabel;
    private JLabel nameLabel;
    private JLabel iconLabel;
    private Color accentColor;

    public StatCard(String icon, String label, String number, Color color) {
        this.accentColor = color;
        setBackground(AppTheme.CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 226, 234), 1, true),
            new EmptyBorder(16, 18, 0, 18)
        ));
        setLayout(new BorderLayout(0, 4));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));

        numberLabel = new JLabel(number);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        numberLabel.setForeground(AppTheme.TEXT_DARK);

        nameLabel = new JLabel(label);
        nameLabel.setFont(AppTheme.FONT_SMALL);
        nameLabel.setForeground(AppTheme.TEXT_MUTED);

        top.add(numberLabel, BorderLayout.WEST);
        top.add(iconLabel, BorderLayout.EAST);

        JPanel accent = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(accentColor);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        accent.setPreferredSize(new Dimension(0, 4));
        accent.setBorder(new EmptyBorder(0, -18, 0, -18));

        add(top, BorderLayout.NORTH);
        add(nameLabel, BorderLayout.CENTER);
        add(accent, BorderLayout.SOUTH);
    }

    public void setNumber(String n) { numberLabel.setText(n); }
    public void setName(String n) { nameLabel.setText(n); }
}
