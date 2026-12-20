package library.app.gui;

import javax.swing.table.DefaultTableModel;

public class ReadOnlyTableModel extends DefaultTableModel {

    private final Class<?>[] columnTypes;

    public ReadOnlyTableModel(String[] columnNames, Class<?>[] columnTypes) {
        super(columnNames, 0);
        this.columnTypes = columnTypes.clone();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex >= 0 && columnIndex < columnTypes.length) {
            return columnTypes[columnIndex];
        }
        return Object.class;
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}