package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Asset;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MaintenanceScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();
    private StyledTable table;

    public MaintenanceScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Maintenance", "Assets currently under maintenance"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 12));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel heading = new JLabel("Assets in Maintenance");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setOpaque(false);
        JButton refreshBtn   = AppTheme.createActionButton("Refresh",        AppTheme.ACCENT);
        JButton availableBtn = AppTheme.createActionButton("Mark Available", AppTheme.SUCCESS);
        refreshBtn.addActionListener(e -> refresh());
        availableBtn.addActionListener(e -> markAvailable());
        btnPanel.add(refreshBtn);
        btnPanel.add(availableBtn);

        topBar.add(heading, BorderLayout.WEST);
        topBar.add(btnPanel, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Asset ID", "Asset Name", "Category", "Brand", "Model", "Cost"});
        card.add(table, BorderLayout.CENTER);

        body.add(card);
        return body;
    }

    public void refresh() {
        table.clearRows();
        for (Asset a : ds.getMaintenanceAssets())
            table.addRow(new Object[]{a.getAssetId(), a.getAssetName(), a.getCategory(),
                a.getBrand(), a.getModel(), String.format("%.2f", a.getCost())});
    }

    private void markAvailable() {
        int row = table.getSelectedModelRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select an asset to mark available.", "Info", JOptionPane.INFORMATION_MESSAGE); return; }
        String id = (String) table.getModel().getValueAt(row, 0);
        Asset asset = ds.findAsset(id);
        if (asset != null) {
            asset.setStatus(Asset.Status.AVAILABLE);
            ds.updateAsset(asset);
            refresh();
            JOptionPane.showMessageDialog(this, "Asset marked as Available.", "Success", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
