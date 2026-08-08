package com.assetms.ui.screens;

import com.assetms.data.DataStore;
import com.assetms.model.Category;
import com.assetms.ui.components.ScreenHeader;
import com.assetms.ui.components.StyledTable;
import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class CategoryScreen extends JPanel {
    private final DataStore ds = DataStore.getInstance();

    private JTextField idField, nameField;
    private StyledTable table;
    private Category selectedCategory;

    private static final String[] PRESETS = {"Laptop", "Desktop", "Printer", "Projector", "Router", "Furniture", "Monitor", "UPS"};

    public CategoryScreen() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.LIGHT_BG);
        add(new ScreenHeader("Categories", "Manage asset categories"), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        loadTable(ds.getCategories());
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

        JLabel heading = new JLabel("Category Details");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 2, 12, 0));
        fields.setOpaque(false);

        idField   = AppTheme.createStyledTextField(); idField.setEditable(false);
        idField.setBackground(new Color(240, 243, 248));
        nameField = AppTheme.createStyledTextField();

        JPanel idPanel   = fieldPanel("Category ID",   idField);
        JPanel namePanel = fieldPanel("Category Name", nameField);

        fields.add(idPanel);
        fields.add(namePanel);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.add(fields, BorderLayout.CENTER);

        JPanel buttonPanel = buildButtons();
        buttonPanel.setBorder(new EmptyBorder(8, 0, 0, 0));
        centerPanel.add(buttonPanel, BorderLayout.SOUTH);

        card.add(centerPanel, BorderLayout.CENTER);

        // Preset chips
        JPanel chipsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        chipsPanel.setOpaque(false);
        JLabel chipsLabel = new JLabel("Quick presets: ");
        chipsLabel.setFont(AppTheme.FONT_SMALL);
        chipsLabel.setForeground(AppTheme.TEXT_MUTED);
        chipsPanel.add(chipsLabel);
        for (String preset : PRESETS) {
            JButton chip = new JButton(preset) {
                boolean hovered = false;
                { addMouseListener(new java.awt.event.MouseAdapter() {
                    public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                    public void mouseExited(java.awt.event.MouseEvent e) { hovered = false; repaint(); }
                }); }
                @Override protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(hovered ? AppTheme.ACCENT : new Color(235, 242, 250));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                    g2.setColor(hovered ? Color.WHITE : AppTheme.ACCENT);
                    g2.setFont(AppTheme.FONT_SMALL);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(getText(), (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                    g2.dispose();
                }
            };
            chip.setPreferredSize(new Dimension(90, 26));
            chip.setBorderPainted(false);
            chip.setContentAreaFilled(false);
            chip.setFocusPainted(false);
            chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            chip.addActionListener(e -> nameField.setText(preset));
            chipsPanel.add(chip);
        }
        card.add(chipsPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel fieldPanel(String label, JTextField field) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(field, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        JButton addBtn = AppTheme.createActionButton("Add",    AppTheme.SUCCESS);
        JButton updBtn = AppTheme.createActionButton("Update", AppTheme.ACCENT);
        JButton delBtn = AppTheme.createActionButton("Delete", AppTheme.DANGER);
        JButton clrBtn = AppTheme.createActionButton("Clear",  AppTheme.TEXT_MUTED);

        addBtn.addActionListener(e -> addCategory());
        updBtn.addActionListener(e -> updateCategory());
        delBtn.addActionListener(e -> deleteCategory());
        clrBtn.addActionListener(e -> clearForm());
        p.add(addBtn); p.add(updBtn); p.add(delBtn); p.add(clrBtn);
        return p;
    }

    private JPanel buildTablePanel() {
        JPanel card = AppTheme.createCard();
        card.setLayout(new BorderLayout(0, 8));
        JLabel heading = new JLabel("All Categories");
        heading.setFont(AppTheme.FONT_BOLD);
        heading.setForeground(AppTheme.TEXT_DARK);
        card.add(heading, BorderLayout.NORTH);

        table = new StyledTable(new String[]{"Category ID", "Category Name"});
        table.getTable().getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) populateForm();
        });
        card.add(table, BorderLayout.CENTER);
        return card;
    }

    private void loadTable(List<Category> list) {
        table.clearRows();
        for (Category c : list) table.addRow(new Object[]{c.getCategoryId(), c.getCategoryName()});
    }

    private void populateForm() {
        int row = table.getSelectedModelRow();
        if (row == -1) return;
        String id = (String) table.getModel().getValueAt(row, 0);
        selectedCategory = ds.getCategories().stream().filter(c -> c.getCategoryId().equals(id)).findFirst().orElse(null);
        if (selectedCategory == null) return;
        idField.setText(selectedCategory.getCategoryId());
        nameField.setText(selectedCategory.getCategoryName());
    }

    private void addCategory() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) { showError("Category name is required."); return; }
        ds.addCategory(new Category(ds.nextCatId(), name));
        loadTable(ds.getCategories()); clearForm();
    }

    private void updateCategory() {
        if (selectedCategory == null) { showError("Select a category to update."); return; }
        selectedCategory.setCategoryName(nameField.getText().trim());
        ds.updateCategory(selectedCategory);
        loadTable(ds.getCategories()); clearForm();
    }

    private void deleteCategory() {
        if (selectedCategory == null) { showError("Select a category to delete."); return; }
        int res = JOptionPane.showConfirmDialog(this, "Delete category " + selectedCategory.getCategoryName() + "?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            ds.deleteCategory(selectedCategory.getCategoryId());
            loadTable(ds.getCategories()); clearForm();
        }
    }

    private void clearForm() {
        selectedCategory = null;
        idField.setText("Auto-generated");
        nameField.setText("");
        table.getTable().clearSelection();
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
