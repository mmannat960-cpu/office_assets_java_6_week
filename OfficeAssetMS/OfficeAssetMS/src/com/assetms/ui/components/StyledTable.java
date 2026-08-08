package com.assetms.ui.components;

import com.assetms.ui.theme.AppTheme;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;

public class StyledTable extends JPanel {
    private JTable table;
    private DefaultTableModel model;
    private JTextField searchField;
    private TableRowSorter<DefaultTableModel> sorter;

    public StyledTable(String[] columns) {
        setLayout(new BorderLayout(0, 8));
        setOpaque(false);

        model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (isRowSelected(row)) {
                    c.setBackground(new Color(210, 230, 255));
                    c.setForeground(AppTheme.TEXT_DARK);
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 252));
                    c.setForeground(AppTheme.TEXT_DARK);
                }
                if (c instanceof JComponent jc)
                    jc.setBorder(new EmptyBorder(6, 10, 6, 10));
                return c;
            }
        };
        table.setFont(AppTheme.FONT_BODY);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(AppTheme.FONT_BOLD);
        header.setBackground(new Color(240, 244, 250));
        header.setForeground(AppTheme.TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 36));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(210, 218, 230)));

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        searchField = AppTheme.createStyledTextField();
        searchField.setPreferredSize(new Dimension(0, 34));
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        JLabel searchIcon = new JLabel("  🔍 ");
        searchIcon.setFont(AppTheme.FONT_BODY);

        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setOpaque(false);
        searchPanel.add(searchIcon, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filter(); }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(new Color(220, 226, 234), 1, true));
        scroll.getViewport().setBackground(Color.WHITE);

        add(searchPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    private void filter() {
        String txt = searchField.getText().trim();
        sorter.setRowFilter(txt.isEmpty() ? null : RowFilter.regexFilter("(?i)" + txt));
    }

    public DefaultTableModel getModel() { return model; }
    public JTable getTable() { return table; }

    public void setData(Object[][] rows) {
        model.setRowCount(0);
        for (Object[] row : rows) model.addRow(row);
    }

    public void addRow(Object[] row) { model.addRow(row); }
    public void clearRows() { model.setRowCount(0); }

    public int getSelectedModelRow() {
        int viewRow = table.getSelectedRow();
        return viewRow == -1 ? -1 : table.convertRowIndexToModel(viewRow);
    }
}
