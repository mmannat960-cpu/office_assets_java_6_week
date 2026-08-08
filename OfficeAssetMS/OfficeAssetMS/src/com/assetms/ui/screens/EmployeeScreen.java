package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Employee;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class EmployeeScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextField idField, nameField, deptField, emailField, phoneField;
    private StyledTable table;
    private Employee selectedEmployee;

    public EmployeeScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Employees", "Manage employee records"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        loadTable(ds.getEmployees());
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

        JLabel heading = new JLabel("Employee Details");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(2, 5, 10, 10));
        fields.setOpaque(false);

        idField    = AppTheme.createStyledTextField(); idField.setEditable(false);
        idField.setBackground(new Color(240, 243, 248));
        nameField  = AppTheme.createStyledTextField();
        deptField  = AppTheme.createStyledTextField();
        emailField = AppTheme.createStyledTextField();
        phoneField = AppTheme.createStyledTextField();

        fields.add(label("Employee ID")); fields.add(label("Full Name")); fields.add(label("Department"));
        fields.add(label("Email"));       fields.add(label("Phone"));
        fields.add(idField);              fields.add(nameField);          fields.add(deptField);
        fields.add(emailField);           fields.add(phoneField);

        card.add(fields, BorderLayout.CENTER);

        JPanel buttonPanel = buildButtons();
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JButton addBtn  = AppTheme.createActionButton("Add",    AppTheme.SUCCESS);
        JButton updBtn  = AppTheme.createActionButton("Update", AppTheme.ACCENT);
        JButton delBtn  = AppTheme.createActionButton("Delete", AppTheme.DANGER);
        JButton clrBtn  = AppTheme.createActionButton("Clear",  AppTheme.TEXT_MUTED);

        addBtn.addActionListener(e -> addEmployee());
        updBtn.addActionListener(e -> updateEmployee());
        delBtn.addActionListener(e -> deleteEmployee());
        clrBtn.addActionListener(e -> clearForm());

        p.add(addBtn); p.add(updBtn); p.add(delBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));

        JLabel heading = new JLabel("All Employees");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Employee ID", "Name", "Department", "Email", "Phone"});
        table.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private void loadTable(List<Employee> list) {
        table.clearRows();
        for (Employee e : list)
            table.addRow(new Object[]{e.getEmployeeId(), e.getName(), e.getDepartment(), e.getEmail(), e.getPhone()});
    }

    private void populateForm() {
        int row = table.getSelectedModelRow();
        if (row == -1) return;
        String id = (String) table.getModel().getValueAt(row, 0);
        selectedEmployee = ds.getEmployees().stream().filter(e -> e.getEmployeeId().equals(id)).findFirst().orElse(null);
        if (selectedEmployee == null) return;
        idField.setText(selectedEmployee.getEmployeeId());
        nameField.setText(selectedEmployee.getName());
        deptField.setText(selectedEmployee.getDepartment());
        emailField.setText(selectedEmployee.getEmail());
        phoneField.setText(selectedEmployee.getPhone());
    }

    private void addEmployee() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Name is required."); return; }
        Employee e = new Employee(ds.nextEmpId(), name, deptField.getText().trim(),
            emailField.getText().trim(), phoneField.getText().trim());
        ds.addEmployee(e);
        loadTable(ds.getEmployees());
        clearForm();
    }

    private void updateEmployee() {
        if (selectedEmployee == null) { showError("Select an employee to update."); return; }
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Name is required."); return; }
        selectedEmployee.setName(name);
        selectedEmployee.setDepartment(deptField.getText().trim());
        selectedEmployee.setEmail(emailField.getText().trim());
        selectedEmployee.setPhone(phoneField.getText().trim());
        ds.updateEmployee(selectedEmployee);
        loadTable(ds.getEmployees());
        clearForm();
    }

    private void deleteEmployee() {
        if (selectedEmployee == null) { showError("Select an employee to delete."); return; }
        int res = JOptionPane.showConfirmDialog(this, "Delete employee " + selectedEmployee.getName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            ds.deleteEmployee(selectedEmployee.getEmployeeId());
            loadTable(ds.getEmployees());
            clearForm();
        }
    }

    private void clearForm() {
        selectedEmployee = null;
        idField.setText(ds.nextEmpId().replace("" + (DataStore.getInstance().getEmployees().size() + 1001), ""));
        // just show placeholder text
        idField.setText("Auto-generated");
        nameField.setText(""); deptField.setText(""); emailField.setText(""); phoneField.setText("");
        table.getTable().clearSelection();
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);
        return l;
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
