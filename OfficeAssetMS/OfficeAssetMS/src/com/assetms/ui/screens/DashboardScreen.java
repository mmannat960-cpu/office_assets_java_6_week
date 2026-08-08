package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Asset;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StatCard;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardScreen extends JPanel {
    private final MainFrame mainFrame;
    private final DataStore ds = DataStore.getInstance();

    private StatCard totalCard, allocatedCard, availableCard, employeeCard, maintCard;

    public DashboardScreen(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);

        add(new ScreenHeader("Dashboard", "Welcome back, Administrator"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel();
        body.setBackground(AppTheme.LIGHT_BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel statsTitle = new JLabel("Overview");
        statsTitle.setFont(AppTheme.FONT_BOLD);
        statsTitle.setForeground(AppTheme.TEXT_DARK);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(statsTitle);
        body.add(Box.createVerticalStrut(12));

        JPanel statsRow = new JPanel(new GridLayout(1, 5, 12, 0));
        statsRow.setOpaque(false);
        statsRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        statsRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        totalCard     = new StatCard("💼", "Total Assets",    "0", AppTheme.ACCENT);
        allocatedCard = new StatCard("📋", "Allocated",       "0", AppTheme.WARNING);
        availableCard = new StatCard("✅", "Available",       "0", AppTheme.SUCCESS);
        employeeCard  = new StatCard("👤", "Employees",       "0", AppTheme.PRIMARY);
        maintCard     = new StatCard("🔧", "Maintenance",     "0", AppTheme.DANGER);

        statsRow.add(totalCard);
        statsRow.add(allocatedCard);
        statsRow.add(availableCard);
        statsRow.add(employeeCard);
        statsRow.add(maintCard);

        body.add(statsRow);
        body.add(Box.createVerticalStrut(28));

        JLabel quickTitle = new JLabel("Quick Access");
        quickTitle.setFont(AppTheme.FONT_BOLD);
        quickTitle.setForeground(AppTheme.TEXT_DARK);
        quickTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(quickTitle);
        body.add(Box.createVerticalStrut(12));

        JPanel quickGrid = new JPanel(new GridLayout(2, 3, 14, 14));
        quickGrid.setOpaque(false);
        quickGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        String[][] quick = {
            {"👤", "Employees",  "Manage employee records",       "Employees"},
            {"💼", "Assets",     "Track office assets",            "Assets"},
            {"📋", "Allocation", "Allocate assets to employees",   "Allocation"},
            {"↩",  "Return",     "Process asset returns",          "Return"},
            {"🔧", "Maintenance","View assets under maintenance",   "Maintenance"},
            {"📊", "Reports",    "View system reports",            "Reports"}
        };
        Color[] colors = {AppTheme.ACCENT, AppTheme.PRIMARY, AppTheme.WARNING,
                          AppTheme.SUCCESS, AppTheme.DANGER, new Color(142, 68, 173)};

        for (int i = 0; i < quick.length; i++) {
            quickGrid.add(buildQuickCard(quick[i][0], quick[i][1], quick[i][2], quick[i][3], colors[i]));
        }

        body.add(quickGrid);
        return body;
    }

    private JPanel buildQuickCard(String icon, String title, String desc, String screen, Color color) {
        JPanel card = new JPanel(new BorderLayout(12, 0)) {
            boolean hovered = false;
            { addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
                public void mouseClicked(java.awt.event.MouseEvent e) { mainFrame.navigate(screen); }
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? new Color(240, 246, 255) : Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(220, 226, 234));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(color);
                g2.fillRoundRect(0, getHeight() - 5, getWidth(), 5, 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(18, 18, 22, 18));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        iconLbl.setForeground(color);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(AppTheme.FONT_BOLD);
        titleLbl.setForeground(AppTheme.TEXT_DARK);

        JLabel descLbl = new JLabel("<html>" + desc + "</html>");
        descLbl.setFont(AppTheme.FONT_SMALL);
        descLbl.setForeground(AppTheme.TEXT_MUTED);

        textPanel.add(titleLbl);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(descLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(textPanel, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        long total = ds.getAssets().size();
        long allocated = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.ALLOCATED).count();
        long available = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.AVAILABLE).count();
        long maint     = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.MAINTENANCE).count();
        long employees = ds.getEmployees().size();

        totalCard.setNumber(String.valueOf(total));
        allocatedCard.setNumber(String.valueOf(allocated));
        availableCard.setNumber(String.valueOf(available));
        employeeCard.setNumber(String.valueOf(employees));
        maintCard.setNumber(String.valueOf(maint));
        revalidate(); repaint();
    }
}
