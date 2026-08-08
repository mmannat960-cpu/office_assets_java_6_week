package com.assetms.ui.components;

import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ScreenHeader extends JPanel {
    public ScreenHeader(String title, String subtitle) {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 226, 234)),
            new EmptyBorder(16, 24, 16, 24)
        ));
        setLayout(new BorderLayout());

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(AppTheme.FONT_TITLE);
        titleLabel.setForeground(AppTheme.TEXT_DARK);

        JLabel subLabel = new JLabel(subtitle);
        subLabel.setFont(AppTheme.FONT_SMALL);
        subLabel.setForeground(AppTheme.TEXT_MUTED);

        left.add(titleLabel);
        left.add(subLabel);

        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"));
        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(AppTheme.FONT_SMALL);
        dateLabel.setForeground(AppTheme.TEXT_MUTED);
        dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);

        add(left, BorderLayout.WEST);
        add(dateLabel, BorderLayout.EAST);
    }
}
