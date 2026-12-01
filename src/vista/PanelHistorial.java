package vista;

import controlador.AccionesControlador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public final class PanelHistorial extends JPanel {

    private static final String[] COLUMNAS = {"Fecha", "Tipo", "Descripcion", "Monto"};

    private final ModeloTabla modeloTabla = new ModeloTabla();
    private final JTable tabla = new JTable(modeloTabla);
    private final JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
    private final JButton agregar = new JButton("Agregar transaccion");
    private final JButton eliminar = new JButton("Eliminar transaccion");
    private AccionesControlador controlador;
    private boolean actualizando;
    private boolean modoEdicion;

    public PanelHistorial() {
        setLayout(new BorderLayout(0, 6));
        setBorder(BorderFactory.createTitledBorder("Historial de transacciones"));

        tabla.setRowHeight(24);
        tabla.setFillsViewportHeight(true);
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(1).setCellEditor(
                new DefaultCellEditor(new JComboBox<>(new String[]{"Ingreso", "Egreso"})));
        tabla.getColumnModel().getColumn(0).setPreferredWidth(95);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(190);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);

        pie.add(agregar);
        pie.add(eliminar);
        pie.setVisible(false);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(pie, BorderLayout.SOUTH);
    }

    public void setControlador(AccionesControlador controlador) {
        this.controlador = controlador;
        agregar.addActionListener(e -> accion(c -> c.agregarTransaccion()));
        eliminar.addActionListener(e -> accion(c -> c.eliminarTransaccionSeleccionada()));
        modeloTabla.addTableModelListener(evento -> {
            if (!actualizando && modoEdicion && this.controlador != null) {
                this.controlador.recalcularResumenEdicion();
            }
        });
    }

    public void mostrarHistorial(List<TransaccionVista> transacciones) {
        detenerEdicion();
        actualizando = true;
        try {
            modeloTabla.setRowCount(0);
            for (TransaccionVista transaccion : transacciones) {
                modeloTabla.addRow(new Object[]{
                    transaccion.fecha(),
                    transaccion.tipo(),
                    transaccion.descripcion(),
                    transaccion.monto()
                });
            }
            tabla.clearSelection();
        } finally {
            actualizando = false;
        }
    }

    public void setModoEdicion(boolean modoEdicion) {
        this.modoEdicion = modoEdicion;
        modeloTabla.setEditable(modoEdicion);
        pie.setVisible(modoEdicion);
        revalidate();
        repaint();
    }

    public void limpiar() {
        actualizando = true;
        try {
            modeloTabla.setRowCount(0);
        } finally {
            actualizando = false;
        }
    }

    public void agregarFilaTransaccion() {
        if (!modoEdicion) {
            return;
        }
        detenerEdicion();
        modeloTabla.addRow(new Object[]{
            LocalDate.now().toString(),
            "Ingreso",
            "",
            "0.00"
        });
        int ultima = modeloTabla.getRowCount() - 1;
        if (ultima >= 0) {
            tabla.setRowSelectionInterval(ultima, ultima);
            tabla.scrollRectToVisible(tabla.getCellRect(ultima, 0, true));
        }
    }

    public void eliminarFilaTransaccionSeleccionada() {
        if (!modoEdicion) {
            return;
        }
        detenerEdicion();
        int fila = tabla.getSelectedRow();
        if (fila >= 0) {
            modeloTabla.removeRow(fila);
        } else if (modeloTabla.getRowCount() > 0) {
            modeloTabla.removeRow(modeloTabla.getRowCount() - 1);
        }
    }

    public List<TransaccionVista> leerHistorial() {
        detenerEdicion();
        List<TransaccionVista> transacciones = new ArrayList<>();
        for (int fila = 0; fila < modeloTabla.getRowCount(); fila++) {
            transacciones.add(new TransaccionVista(
                    valor(fila, 0),
                    valor(fila, 1),
                    valor(fila, 2),
                    valor(fila, 3)));
        }
        return transacciones;
    }

    private String valor(int fila, int columna) {
        Object valor = modeloTabla.getValueAt(fila, columna);
        return valor == null ? "" : valor.toString().trim();
    }

    private void detenerEdicion() {
        if (tabla.isEditing() && tabla.getCellEditor() != null) {
            tabla.getCellEditor().stopCellEditing();
        }
    }

    private void accion(java.util.function.Consumer<AccionesControlador> llamada) {
        if (controlador != null) {
            llamada.accept(controlador);
        }
    }

    private static final class ModeloTabla extends DefaultTableModel {

        private boolean editable;

        ModeloTabla() {
            super(COLUMNAS, 0);
        }

        void setEditable(boolean editable) {
            this.editable = editable;
        }

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return editable;
        }
    }
}
