package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.*;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportsScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextArea assetArea, employeeArea, allocArea, maintArea;

    public ReportsScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Reports", "System reports and analytics"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridLayout(2, 2, 16, 16));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        assetArea    = createTextArea();
        employeeArea = createTextArea();
        allocArea    = createTextArea();
        maintArea    = createTextArea();

        body.add(buildReportCard("Asset Summary",     "📦", assetArea,    AppTheme.ACCENT));
        body.add(buildReportCard("Employee Report",   "👤", employeeArea, AppTheme.PRIMARY));
        body.add(buildReportCard("Allocation Report", "📋", allocArea,    AppTheme.WARNING));
        body.add(buildReportCard("Maintenance Report","🔧", maintArea,    AppTheme.DANGER));
        return body;
    }

    private JPanel buildReportCard(String title, String icon, JTextArea area, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 226, 234), 1, true),
            new EmptyBorder(16, 16, 16, 16)
        ));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);

        JLabel titleLbl = new JLabel(icon + "  " + title);
        titleLbl.setFont(AppTheme.FONT_BOLD);
        titleLbl.setForeground(color);

        JButton refreshBtn = AppTheme.createActionButton("Refresh", color);
        refreshBtn.setPreferredSize(new Dimension(90, 28));
        refreshBtn.addActionListener(e -> refresh());

        topBar.add(titleLbl, BorderLayout.WEST);
        topBar.add(refreshBtn, BorderLayout.EAST);

        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(new LineBorder(new Color(235, 240, 245), 1));

        card.add(topBar, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);

        // colored bottom bar
        JPanel bar = new JPanel();
        bar.setBackground(color);
        bar.setPreferredSize(new Dimension(0, 3));
        card.add(bar, BorderLayout.SOUTH);

        return card;
    }

    private JTextArea createTextArea() {
        JTextArea area = new JTextArea();
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setEditable(false);
        area.setBackground(new Color(250, 251, 253));
        area.setForeground(AppTheme.TEXT_DARK);
        area.setBorder(new EmptyBorder(8, 10, 8, 10));
        return area;
    }

    public void refresh() {
        generateAssetReport();
        generateEmployeeReport();
        generateAllocationReport();
        generateMaintenanceReport();
    }

    private void generateAssetReport() {
        long total    = ds.getAssets().size();
        long avail    = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.AVAILABLE).count();
        long alloc    = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.ALLOCATED).count();
        long maint    = ds.getAssets().stream().filter(a -> a.getStatus() == Asset.Status.MAINTENANCE).count();
        double total$ = ds.getAssets().stream().mapToDouble(Asset::getCost).sum();

        StringBuilder sb = new StringBuilder();
        sb.append("=== ASSET SUMMARY ===\n\n");
        sb.append(String.format("  Total Assets     : %d\n", total));
        sb.append(String.format("  Available        : %d\n", avail));
        sb.append(String.format("  Allocated        : %d\n", alloc));
        sb.append(String.format("  Under Maintenance: %d\n", maint));
        sb.append(String.format("\n  Total Asset Value: %.2f\n", total$));
        assetArea.setText(sb.toString());
    }

    private void generateEmployeeReport() {
        long total = ds.getEmployees().size();
        Map<String, Long> byDept = ds.getEmployees().stream()
            .collect(Collectors.groupingBy(Employee::getDepartment, Collectors.counting()));

        StringBuilder sb = new StringBuilder();
        sb.append("=== EMPLOYEE REPORT ===\n\n");
        sb.append(String.format("  Total Employees: %d\n\n", total));
        sb.append("  By Department:\n");
        byDept.forEach((dept, count) -> sb.append(String.format("    %-20s: %d\n", dept, count)));
        employeeArea.setText(sb.toString());
    }

    private void generateAllocationReport() {
        long total    = ds.getAllocations().size();
        long active   = ds.getAllocations().stream().filter(a -> "Active".equals(a.getStatus())).count();
        long returned = ds.getAllocations().stream().filter(a -> "Returned".equals(a.getStatus())).count();

        StringBuilder sb = new StringBuilder();
        sb.append("=== ALLOCATION REPORT ===\n\n");
        sb.append(String.format("  Total Allocations: %d\n", total));
        sb.append(String.format("  Active           : %d\n", active));
        sb.append(String.format("  Returned         : %d\n\n", returned));
        sb.append("  Active Allocations:\n");
        ds.getActiveAllocations().forEach(a -> {
            Employee emp = ds.findEmployee(a.getEmployeeId());
            Asset ast    = ds.findAsset(a.getAssetId());
            sb.append(String.format("    %s -> %s [%s]\n",
                emp != null ? emp.getName() : a.getEmployeeId(),
                ast != null ? ast.getAssetName() : a.getAssetId(),
                a.getExpectedReturnDate()));
        });
        allocArea.setText(sb.toString());
    }

    private void generateMaintenanceReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== MAINTENANCE REPORT ===\n\n");
        sb.append(String.format("  Assets in Maintenance: %d\n\n", ds.getMaintenanceAssets().size()));
        ds.getMaintenanceAssets().forEach(a -> sb.append(String.format(
            "  [%s] %s (%s)\n      Brand: %s  Model: %s\n",
            a.getAssetId(), a.getAssetName(), a.getCategory(), a.getBrand(), a.getModel())));
        if (ds.getMaintenanceAssets().isEmpty()) sb.append("  No assets in maintenance.\n");
        maintArea.setText(sb.toString());
    }
}
