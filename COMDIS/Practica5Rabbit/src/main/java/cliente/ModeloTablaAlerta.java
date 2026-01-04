// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import comun.Alerta;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class ModeloTablaAlerta extends AbstractTableModel {
    private final List<Alerta> data = new ArrayList<>();
    private final String[] cols = {"Valor", "Tipo", "Umbral (€)", "Cola"};

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return cols.length;
    }

    @Override
    public String getColumnName(int column) {
        return cols[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Alerta a = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> a.getNombre();
            case 1 -> a.getTipo();
            case 2 -> a.getUmbral();
            case 3 -> a.getColaNotificaciones();
            default -> "";
        };
    }

    public void addAlerta(Alerta a) {
        data.add(a);
        int idx = data.size() - 1;
        fireTableRowsInserted(idx, idx);
    }
}
