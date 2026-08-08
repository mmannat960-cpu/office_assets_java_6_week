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

public class ReturnScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JComboBox<String> allocationCombo, conditionCombo;
    private JTextField employeeField, assetField, returnDateField;
    private StyledTable table;

    public ReturnScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Return", "Process asset returns"), BorderLayout.NORTH);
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

        JLabel heading = new JLabel("Return Asset");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 5, 10, 10));
        fields.setOpaque(false);

        allocationCombo = new JComboBox<>();
        allocationCombo.setFont(AppTheme.FONT_BODY);
        allocationCombo.addActionListener(e -> autoFill());

        employeeField = AppTheme.createStyledTextField(); employeeField.setEditable(false);
        employeeField.setBackground(new Color(240, 243, 248));
        assetField = AppTheme.createStyledTextField(); assetField.setEditable(false);
        assetField.setBackground(new Color(240, 243, 248));
        returnDateField = AppTheme.createStyledTextField();
        returnDateField.setText(LocalDate.now().toString());
        conditionCombo = AppTheme.createStyledCombo(new String[]{"Good", "Damaged"});

        fields.add(lbl("Allocation ID")); fields.add(lbl("Employee (auto)")); fields.add(lbl("Asset (auto)"));
        fields.add(lbl("Return Date"));   fields.add(lbl("Condition"));
        fields.add(allocationCombo);      fields.add(employeeField);          fields.add(assetField);
        fields.add(returnDateField);      fields.add(conditionCombo);

        card.add(fields, BorderLayout.CENTER);

        JPanel buttonPanel = buildButtons();
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JButton retBtn = AppTheme.createActionButton("Return", AppTheme.SUCCESS);
        JButton clrBtn = AppTheme.createActionButton("Clear",  AppTheme.TEXT_MUTED);
        retBtn.addActionListener(e -> processReturn());
        clrBtn.addActionListener(e -> clearForm());
        p.add(retBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));
        JLabel heading = new JLabel("Return History");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Allocation ID", "Employee", "Asset", "Return Date", "Condition"});
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        allocationCombo.removeAllItems();
        for (Allocation a : ds.getActiveAllocations()) {
            allocationCombo.addItem(a.getAllocationId());
        }
        loadTable();
    }

    private void autoFill() {
        String alcId = (String) allocationCombo.getSelectedItem();
        if (alcId == null) return;
        Allocation alc = ds.findAllocation(alcId);
        if (alc == null) { employeeField.setText(""); assetField.setText(""); return; }
        Employee emp = ds.findEmployee(alc.getEmployeeId());
        Asset ast    = ds.findAsset(alc.getAssetId());
        employeeField.setText(emp != null ? emp.getName() : alc.getEmployeeId());
        assetField.setText(ast != null ? ast.getAssetName() : alc.getAssetId());
    }

    private void processReturn() {
        String alcId = (String) allocationCombo.getSelectedItem();
        if (alcId == null) { showError("Select an allocation to return."); return; }
        Allocation alc = ds.findAllocation(alcId);
        if (alc == null) return;

        String returnDate = returnDateField.getText().trim();
        String condition  = (String) conditionCombo.getSelectedItem();

        AssetReturn ret = new AssetReturn(alcId, alc.getEmployeeId(), alc.getAssetId(), returnDate, condition);
        ds.addReturn(ret);

        alc.setStatus("Returned");
        ds.updateAllocation(alc);

        Asset asset = ds.findAsset(alc.getAssetId());
        if (asset != null) {
            asset.setStatus("Damaged".equals(condition) ? Asset.Status.MAINTENANCE : Asset.Status.AVAILABLE);
            ds.updateAsset(asset);
        }

        refresh(); clearForm();
        JOptionPane.showMessageDialog(this, "Asset returned successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadTable() {
        table.clearRows();
        for (AssetReturn r : ds.getReturns()) {
            Employee emp = ds.findEmployee(r.getEmployeeId());
            Asset ast    = ds.findAsset(r.getAssetId());
            table.addRow(new Object[]{
                r.getAllocationId(),
                emp != null ? emp.getName() : r.getEmployeeId(),
                ast != null ? ast.getAssetName() : r.getAssetId(),
                r.getReturnDate(), r.getCondition()
            });
        }
    }

    private void clearForm() {
        returnDateField.setText(LocalDate.now().toString());
        conditionCombo.setSelectedIndex(0);
        employeeField.setText(""); assetField.setText("");
        if (allocationCombo.getItemCount() > 0) allocationCombo.setSelectedIndex(0);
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
