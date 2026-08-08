package com.assetms.ui.screens;

import com.assetms.ui.components.SidebarPanel;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {
    private final SidebarPanel sidebar = new SidebarPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private DashboardScreen dashboardScreen;
    private EmployeeScreen employeeScreen;
    private AssetScreen assetScreen;
    private CategoryScreen categoryScreen;
    private VendorScreen vendorScreen;
    private AllocationScreen allocationScreen;
    private ReturnScreen returnScreen;
    private MaintenanceScreen maintenanceScreen;
    private ReportsScreen reportsScreen;

    public MainFrame() {
        setTitle("Office Asset Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 620));
        setLocationRelativeTo(null);

        dashboardScreen  = new DashboardScreen(this);
        employeeScreen   = new EmployeeScreen();
        assetScreen      = new AssetScreen();
        categoryScreen   = new CategoryScreen();
        vendorScreen     = new VendorScreen();
        allocationScreen = new AllocationScreen();
        returnScreen     = new ReturnScreen();
        maintenanceScreen = new MaintenanceScreen();
        reportsScreen    = new ReportsScreen();

        contentPanel.setBackground(AppTheme.LIGHT_BG);
        contentPanel.add(dashboardScreen,  "Dashboard");
        contentPanel.add(employeeScreen,   "Employees");
        contentPanel.add(assetScreen,      "Assets");
        contentPanel.add(categoryScreen,   "Categories");
        contentPanel.add(vendorScreen,     "Vendors");
        contentPanel.add(allocationScreen, "Allocation");
        contentPanel.add(returnScreen,     "Return");
        contentPanel.add(maintenanceScreen,"Maintenance");
        contentPanel.add(reportsScreen,    "Reports");

        sidebar.setNavigationListener(this::navigate);
        sidebar.setLogoutListener(this::logout);
        sidebar.selectByName("Dashboard");

        setLayout(new BorderLayout());
        add(sidebar, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        navigate("Dashboard");
    }

    public void navigate(String screen) {
        cardLayout.show(contentPanel, screen);
        sidebar.selectByName(screen);
        switch (screen) {
            case "Dashboard"   -> dashboardScreen.refresh();
            case "Allocation"  -> allocationScreen.refresh();
            case "Return"      -> returnScreen.refresh();
            case "Maintenance" -> maintenanceScreen.refresh();
            case "Reports"     -> reportsScreen.refresh();
            case "Assets"      -> assetScreen.refresh();
        }
    }

    public void logout() {
        int res = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?", "Logout", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new LoginScreen().setVisible(true));
        }
    }
}
