package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.*;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class AllocationScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextField idField, allocDateField, returnDateField;
    private JComboBox<String> employeeCombo, assetCombo;
    private StyledTable table;

    public AllocationScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Allocation", "Allocate assets to employees"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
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

        JLabel heading = new JLabel("New Allocation");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 5, 10, 10));
        fields.setOpaque(false);

        idField        = AppTheme.createStyledTextField(); idField.setEditable(false);
        idField.setText("Auto-generated");
        idField.setBackground(new Color(240, 243, 248));
        allocDateField = AppTheme.createStyledTextField();
        allocDateField.setText(LocalDate.now().toString());
        returnDateField = AppTheme.createStyledTextField();
        returnDateField.setText(LocalDate.now().plusMonths(6).toString());

        employeeCombo = new JComboBox<>();
        employeeCombo.setFont(AppTheme.FONT_BODY);
        assetCombo = new JComboBox<>();
        assetCombo.setFont(AppTheme.FONT_BODY);

        fields.add(lbl("Allocation ID")); fields.add(lbl("Employee"));    fields.add(lbl("Available Asset"));
        fields.add(lbl("Alloc. Date"));   fields.add(lbl("Expected Return"));
        fields.add(idField);              fields.add(employeeCombo);      fields.add(assetCombo);
        fields.add(allocDateField);       fields.add(returnDateField);

        card.add(fields, BorderLayout.CENTER);

        JPanel buttonPanel = buildButtons();
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JButton allocBtn = AppTheme.createActionButton("Allocate", AppTheme.SUCCESS);
        JButton clrBtn   = AppTheme.createActionButton("Clear",    AppTheme.TEXT_MUTED);
        allocBtn.addActionListener(e -> allocate());
        clrBtn.addActionListener(e -> clearForm());
        p.add(allocBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));
        JLabel heading = new JLabel("All Allocations");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Allocation ID", "Employee", "Asset", "Alloc. Date", "Return Date", "Status"});
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        employeeCombo.removeAllItems();
        ds.getEmployees().forEach(e -> employeeCombo.addItem(e.getEmployeeId() + " - " + e.getName()));

        assetCombo.removeAllItems();
        ds.getAvailableAssets().forEach(a -> assetCombo.addItem(a.getAssetId() + " - " + a.getAssetName()));

        loadTable();
    }

    private void loadTable() {
        table.clearRows();
        for (Allocation a : ds.getAllocations()) {
            Employee emp = ds.findEmployee(a.getEmployeeId());
            Asset ast    = ds.findAsset(a.getAssetId());
            table.addRow(new Object[]{
                a.getAllocationId(),
                emp != null ? emp.getName() : a.getEmployeeId(),
                ast != null ? ast.getAssetName() : a.getAssetId(),
                a.getAllocationDate(), a.getExpectedReturnDate(), a.getStatus()
            });
        }
    }

    private void allocate() {
        if (employeeCombo.getItemCount() == 0) { showError("No employees available."); return; }
        if (assetCombo.getItemCount() == 0)    { showError("No available assets."); return; }

        String empItem = (String) employeeCombo.getSelectedItem();
        String astItem = (String) assetCombo.getSelectedItem();
        String empId = empItem.split(" - ")[0];
        String astId = astItem.split(" - ")[0];

        String allocDate  = allocDateField.getText().trim();
        String returnDate = returnDateField.getText().trim();
        if (allocDate.isEmpty()) { showError("Allocation date is required."); return; }

        Allocation alloc = new Allocation(ds.nextAlcId(), empId, astId, allocDate, returnDate, "Active");
        ds.addAllocation(alloc);

        Asset asset = ds.findAsset(astId);
        if (asset != null) { asset.setStatus(Asset.Status.ALLOCATED); ds.updateAsset(asset); }

        refresh(); clearForm();
        JOptionPane.showMessageDialog(this, "Asset allocated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearForm() {
        allocDateField.setText(LocalDate.now().toString());
        returnDateField.setText(LocalDate.now().plusMonths(6).toString());
        if (employeeCombo.getItemCount() > 0) employeeCombo.setSelectedIndex(0);
        if (assetCombo.getItemCount() > 0) assetCombo.setSelectedIndex(0);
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
}
