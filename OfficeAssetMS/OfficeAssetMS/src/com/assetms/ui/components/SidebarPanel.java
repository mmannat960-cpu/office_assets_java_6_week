package com.assetms.ui.components;

import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class SidebarPanel extends JPanel {
    private final List<JButton> menuButtons = new ArrayList<>();
    private JButton selectedButton;
    private Consumer<String> navigationListener;
    private Runnable logoutListener;

    private static final String[][] MENU_ITEMS = {
        {"Dashboard",   "⊞"},
        {"Employees",   "👤"},
        {"Assets",      "💼"},
        {"Categories",  "🗂"},
        {"Vendors",     "🏪"},
        {"Allocation",  "📋"},
        {"Return",      "↩"},
        {"Maintenance", "🔧"},
        {"Reports",     "📊"}
    };

    public SidebarPanel() {
        setPreferredSize(new Dimension(210, 0));
        setBackground(AppTheme.SIDEBAR_BG);
        setLayout(new BorderLayout());

        add(buildTop(), BorderLayout.NORTH);
        add(buildMenu(), BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
    }

    private JPanel buildTop() {
        JPanel p = new JPanel();
        p.setBackground(AppTheme.SIDEBAR_BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(24, 16, 12, 16));

        JLabel icon = new JLabel("🏢");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = new JLabel("AssetMS");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Office Asset Manager");
        sub.setFont(AppTheme.FONT_SMALL);
        sub.setForeground(new Color(160, 180, 210));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(icon);
        p.add(Box.createVerticalStrut(6));
        p.add(title);
        p.add(Box.createVerticalStrut(2));
        p.add(sub);
        p.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(52, 73, 120));
        p.add(sep);
        return p;
    }

    private JScrollPane buildMenu() {
        JPanel menu = new JPanel();
        menu.setBackground(AppTheme.SIDEBAR_BG);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(8, 8, 8, 8));

        for (String[] item : MENU_ITEMS) {
            JButton btn = createMenuButton(item[1] + "  " + item[0], item[0]);
            menuButtons.add(btn);
            menu.add(btn);
            menu.add(Box.createVerticalStrut(2));
        }

        JScrollPane sp = new JScrollPane(menu);
        sp.setBorder(null);
        sp.setBackground(AppTheme.SIDEBAR_BG);
        sp.getViewport().setBackground(AppTheme.SIDEBAR_BG);
        sp.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JButton createMenuButton(String label, String screen) {
        JButton btn = new JButton(label) {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean selected = this == selectedButton;
                if (selected) g2.setColor(AppTheme.SIDEBAR_SEL);
                else if (hovered) g2.setColor(AppTheme.SIDEBAR_HOV);
                else g2.setColor(AppTheme.SIDEBAR_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(selected ? AppTheme.FONT_BOLD : AppTheme.FONT_BODY);
                g2.drawString(getText(), 14, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                g2.dispose();
            }
        };
        btn.setFont(AppTheme.FONT_BODY);
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setPreferredSize(new Dimension(190, 38));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            setSelected(btn);
            if (navigationListener != null) navigationListener.accept(screen);
        });
        return btn;
    }

    private JPanel buildBottom() {
        JPanel p = new JPanel();
        p.setBackground(AppTheme.SIDEBAR_BG);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(8, 8, 16, 8));

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(52, 73, 120));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        p.add(sep);
        p.add(Box.createVerticalStrut(10));

        JLabel userIcon = new JLabel("👤  Administrator");
        userIcon.setFont(AppTheme.FONT_BODY);
        userIcon.setForeground(new Color(180, 200, 220));
        userIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        p.add(userIcon);
        p.add(Box.createVerticalStrut(8));

        JButton logout = new JButton("⏻  Logout") {
            boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? AppTheme.DANGER.darker() : AppTheme.DANGER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(AppTheme.FONT_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                    getHeight() / 2 + fm.getAscent() / 2 - 2);
                g2.dispose();
            }
        };
        logout.setFont(AppTheme.FONT_BOLD);
        logout.setForeground(Color.WHITE);
        logout.setPreferredSize(new Dimension(190, 36));
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        logout.setBorderPainted(false);
        logout.setContentAreaFilled(false);
        logout.setFocusPainted(false);
        logout.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logout.addActionListener(e -> { if (logoutListener != null) logoutListener.run(); });
        p.add(logout);
        return p;
    }

    public void setSelected(JButton btn) {
        selectedButton = btn;
        menuButtons.forEach(JComponent::repaint);
    }

    public void selectByName(String name) {
        menuButtons.stream()
            .filter(b -> b.getText().contains(name))
            .findFirst()
            .ifPresent(this::setSelected);
    }

    public void setNavigationListener(Consumer<String> listener) { this.navigationListener = listener; }
    public void setLogoutListener(Runnable listener) { this.logoutListener = listener; }
}
