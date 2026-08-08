package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Vendor;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class VendorScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextField idField, nameField, addressField, phoneField, emailField;
    private StyledTable table;
    private Vendor selectedVendor;

    public VendorScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Vendors", "Manage vendor records"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        loadTable(ds.getVendors());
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

        JLabel heading = new JLabel("Vendor Details");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 5, 10, 10));
        fields.setOpaque(false);

        idField      = AppTheme.createStyledTextField(); idField.setEditable(false);
        idField.setBackground(new Color(240, 243, 248));
        nameField    = AppTheme.createStyledTextField();
        addressField = AppTheme.createStyledTextField();
        phoneField   = AppTheme.createStyledTextField();
        emailField   = AppTheme.createStyledTextField();

        fields.add(lbl("Vendor ID"));  fields.add(lbl("Vendor Name")); fields.add(lbl("Address"));
        fields.add(lbl("Phone"));      fields.add(lbl("Email"));
        fields.add(idField);           fields.add(nameField);          fields.add(addressField);
        fields.add(phoneField);        fields.add(emailField);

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
        JButton updBtn = AppTheme.createActionButton("Update", AppTheme.ACCENT);
        JButton delBtn = AppTheme.createActionButton("Delete", AppTheme.DANGER);
        JButton clrBtn = AppTheme.createActionButton("Clear",  AppTheme.TEXT_MUTED);

        addBtn.addActionListener(e -> addVendor());
        updBtn.addActionListener(e -> updateVendor());
        delBtn.addActionListener(e -> deleteVendor());
        clrBtn.addActionListener(e -> clearForm());
        p.add(addBtn); p.add(updBtn); p.add(delBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));
        JLabel heading = new JLabel("All Vendors");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Vendor ID", "Name", "Address", "Phone", "Email"});
        table.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private void loadTable(List<Vendor> list) {
        table.clearRows();
        for (Vendor v : list)
            table.addRow(new Object[]{v.getVendorId(), v.getVendorName(), v.getAddress(), v.getPhone(), v.getEmail()});
    }

    private void populateForm() {
        int row = table.getSelectedModelRow();
        if (row == -1) return;
        String id = (String) table.getModel().getValueAt(row, 0);
        selectedVendor = ds.getVendors().stream().filter(v -> v.getVendorId().equals(id)).findFirst().orElse(null);
        if (selectedVendor == null) return;
        idField.setText(selectedVendor.getVendorId());
        nameField.setText(selectedVendor.getVendorName());
        addressField.setText(selectedVendor.getAddress());
        phoneField.setText(selectedVendor.getPhone());
        emailField.setText(selectedVendor.getEmail());
    }

    private void addVendor() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Vendor name is required."); return; }
        ds.addVendor(new Vendor(ds.nextVenId(), name, addressField.getText().trim(),
            phoneField.getText().trim(), emailField.getText().trim()));
        loadTable(ds.getVendors()); clearForm();
    }

    private void updateVendor() {
        if (selectedVendor == null) { showError("Select a vendor to update."); return; }
        selectedVendor.setVendorName(nameField.getText().trim());
        selectedVendor.setAddress(addressField.getText().trim());
        selectedVendor.setPhone(phoneField.getText().trim());
        selectedVendor.setEmail(emailField.getText().trim());
        ds.updateVendor(selectedVendor);
        loadTable(ds.getVendors()); clearForm();
    }

    private void deleteVendor() {
        if (selectedVendor == null) { showError("Select a vendor to delete."); return; }
        int res = JOptionPane.showConfirmDialog(this, "Delete vendor " + selectedVendor.getVendorName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            ds.deleteVendor(selectedVendor.getVendorId());
            loadTable(ds.getVendors()); clearForm();
        }
    }

    private void clearForm() {
        selectedVendor = null;
        idField.setText("Auto-generated");
        nameField.setText(""); addressField.setText(""); phoneField.setText(""); emailField.setText("");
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
}
