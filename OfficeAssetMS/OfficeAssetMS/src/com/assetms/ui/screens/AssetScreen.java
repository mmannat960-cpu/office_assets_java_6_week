package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Asset;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class AssetScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextField idField, nameField, brandField, modelField, dateField, costField;
    private JComboBox<String> categoryCombo, statusCombo;
    private StyledTable table;
    private Asset selectedAsset;

    public AssetScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Assets", "Manage office assets"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setBackground(AppTheme.LIGHT_BG);
        body.setBorder(new EmptyBorder(20, 24, 20, 24));
        body.add(buildForm(), BorderLayout.NORTH);
        body.add(buildTablePanel(), BorderLayout.CENTER);
        return body;
    }

    private JPanel buildForm() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 12));

        JLabel heading = new JLabel("Asset Details");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(4, 4, 10, 10));
        fields.setOpaque(false);

        idField    = AppTheme.createStyledTextField(); idField.setEditable(false);
        idField.setBackground(new Color(240, 243, 248));
        nameField  = AppTheme.createStyledTextField();
        brandField = AppTheme.createStyledTextField();
        modelField = AppTheme.createStyledTextField();
        dateField  = AppTheme.createStyledTextField();
        costField  = AppTheme.createStyledTextField();

        String[] cats = ds.getCategories().stream().map(c -> c.getCategoryName()).toArray(String[]::new);
        categoryCombo = AppTheme.createStyledCombo(cats);
        statusCombo   = AppTheme.createStyledCombo(new String[]{"AVAILABLE", "ALLOCATED", "MAINTENANCE"});

        // Row 1: Labels
        fields.add(lbl("Asset ID")); fields.add(lbl("Asset Name")); fields.add(lbl("Category")); fields.add(lbl("Brand"));
        // Row 2: Fields
        fields.add(idField); fields.add(nameField); fields.add(categoryCombo); fields.add(brandField);
        // Row 3: Labels
        fields.add(lbl("Model")); fields.add(lbl("Purchase Date")); fields.add(lbl("Cost (₹)")); fields.add(lbl("Status"));
        // Row 4: Fields
        fields.add(modelField); fields.add(dateField); fields.add(costField); fields.add(statusCombo);

        card.add(fields, BorderLayout.CENTER);

        JPanel buttonPanel = buildButtons();
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JButton addBtn = AppTheme.createActionButton("Add",    AppTheme.SUCCESS);
        JButton edtBtn = AppTheme.createActionButton("Edit",   AppTheme.ACCENT);
        JButton delBtn = AppTheme.createActionButton("Delete", AppTheme.DANGER);
        JButton clrBtn = AppTheme.createActionButton("Clear",  AppTheme.TEXT_MUTED);

        addBtn.addActionListener(e -> addAsset());
        edtBtn.addActionListener(e -> updateAsset());
        delBtn.addActionListener(e -> deleteAsset());
        clrBtn.addActionListener(e -> clearForm());
        p.add(addBtn); p.add(edtBtn); p.add(delBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));
        JLabel heading = new JLabel("All Assets");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Asset ID", "Name", "Category", "Brand", "Model", "Date", "Cost", "Status"});
        table.getTable().getColumnModel().getColumn(7).setCellRenderer(new StatusCellRenderer());
        table.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        loadTable(ds.getAssets());
        // refresh category combo
        if (categoryCombo != null) {
            categoryCombo.removeAllItems();
            ds.getCategories().forEach(c -> categoryCombo.addItem(c.getCategoryName()));
        }
    }

    private void loadTable(List<Asset> list) {
        table.clearRows();
        for (Asset a : list)
            table.addRow(new Object[]{a.getAssetId(), a.getAssetName(), a.getCategory(),
                a.getBrand(), a.getModel(), a.getPurchaseDate(),
                String.format("%.2f", a.getCost()), a.getStatus().name()});
    }

    private void populateForm() {
        int row = table.getSelectedModelRow();
        if (row == -1) return;
        String id = (String) table.getModel().getValueAt(row, 0);
        selectedAsset = ds.getAssets().stream().filter(a -> a.getAssetId().equals(id)).findFirst().orElse(null);
        if (selectedAsset == null) return;
        idField.setText(selectedAsset.getAssetId());
        nameField.setText(selectedAsset.getAssetName());
        categoryCombo.setSelectedItem(selectedAsset.getCategory());
        brandField.setText(selectedAsset.getBrand());
        modelField.setText(selectedAsset.getModel());
        dateField.setText(selectedAsset.getPurchaseDate());
        costField.setText(String.valueOf(selectedAsset.getCost()));
        statusCombo.setSelectedItem(selectedAsset.getStatus().name());
    }

    private void addAsset() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Asset Name is required."); return; }
        double cost = 0;
        try { cost = Double.parseDouble(costField.getText().trim()); } catch (NumberFormatException ignored) {}
        Asset a = new Asset(ds.nextAstId(), name,
            (String) categoryCombo.getSelectedItem(),
            brandField.getText().trim(), modelField.getText().trim(),
            dateField.getText().trim(), cost,
            Asset.Status.valueOf((String) statusCombo.getSelectedItem()));
        ds.addAsset(a);
        refresh(); clearForm();
    }

    private void updateAsset() {
        if (selectedAsset == null) { showError("Select an asset to update."); return; }
        selectedAsset.setAssetName(nameField.getText().trim());
        selectedAsset.setCategory((String) categoryCombo.getSelectedItem());
        selectedAsset.setBrand(brandField.getText().trim());
        selectedAsset.setModel(modelField.getText().trim());
        selectedAsset.setPurchaseDate(dateField.getText().trim());
        try { selectedAsset.setCost(Double.parseDouble(costField.getText().trim())); } catch (NumberFormatException ignored) {}
        selectedAsset.setStatus(Asset.Status.valueOf((String) statusCombo.getSelectedItem()));
        ds.updateAsset(selectedAsset);
        refresh(); clearForm();
    }

    private void deleteAsset() {
        if (selectedAsset == null) { showError("Select an asset to delete."); return; }
        int res = JOptionPane.showConfirmDialog(this, "Delete asset " + selectedAsset.getAssetName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            ds.deleteAsset(selectedAsset.getAssetId());
            refresh(); clearForm();
        }
    }

    private void clearForm() {
        selectedAsset = null;
        idField.setText("Auto-generated");
        nameField.setText(""); brandField.setText(""); modelField.setText("");
        dateField.setText(""); costField.setText("");
        if (categoryCombo.getItemCount() > 0) categoryCombo.setSelectedIndex(0);
        statusCombo.setSelectedIndex(0);
        table.getTable().clearSelection();
    }

    private JLabel lbl(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);
        return l;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            String s = v != null ? v.toString() : "";
            if (!sel) {
                switch (s) {
                    case "AVAILABLE"   -> setForeground(AppTheme.SUCCESS);
                    case "ALLOCATED"   -> setForeground(AppTheme.ACCENT);
                    case "MAINTENANCE" -> setForeground(AppTheme.DANGER);
                    default            -> setForeground(AppTheme.TEXT_DARK);
                }
            }
            setFont(AppTheme.FONT_BOLD);
            return this;
        }
    }
}
