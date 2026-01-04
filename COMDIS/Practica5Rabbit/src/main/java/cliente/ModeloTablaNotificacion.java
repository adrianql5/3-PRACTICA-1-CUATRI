// Copyright (c) 2025 Adrián Quiroga Linares Lectura y referencia permitidas; reutilización y plagio prohibidos

package cliente;

import comun.NotificacionAlerta;

import javax.swing.table.AbstractTableModel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ModeloTablaNotificacion extends AbstractTableModel {
    private final List<NotificacionAlerta> data = new ArrayList<>();
    private final String[] cols = {"Hora", "Valor", "Precio (€)", "Variación", "Tipo", "Umbral (€)"};
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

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
        NotificacionAlerta n = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> fmt.format(new Date(n.getTimestamp()));
            case 1 -> safeNombre(n);
            case 2 -> n.getCotizacion().getPrecio();
            case 3 -> n.getCotizacion().getVariacion();
            case 4 -> n.getAlerta().getTipo();
            case 5 -> n.getAlerta().getUmbral();
            default -> "";
        };
    }

    public void addNotificacion(NotificacionAlerta n) {
        data.add(n);
        int idx = data.size() - 1;
        fireTableRowsInserted(idx, idx);
    }

    private String safeNombre(NotificacionAlerta n) {
        try {
            return n.getCotizacion().getNombre();
        } catch (NoSuchMethodError | Exception e) {
            return "VALOR";
        }
    }
}
