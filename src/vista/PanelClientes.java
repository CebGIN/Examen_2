package vista;

import controlador.AccionesControlador;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

public final class PanelClientes extends JPanel {

    private final DefaultListModel<String> modeloLista = new DefaultListModel<>();
    private final JList<String> lista = new JList<>(modeloLista);
    private final JButton eliminarListado = new JButton("Eliminar listado");
    private AccionesControlador controlador;
    private boolean actualizando;
    private boolean modoEdicion;

    public PanelClientes() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createTitledBorder("Clientes"));

        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        lista.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        lista.setVisibleRowCount(18);
        add(new JScrollPane(lista), BorderLayout.CENTER);
        add(eliminarListado, BorderLayout.SOUTH);
    }

    public void setControlador(AccionesControlador controlador) {
        this.controlador = controlador;
        lista.addListSelectionListener(evento -> {
            if (actualizando || evento.getValueIsAdjusting() || this.controlador == null) {
                return;
            }
            int indice = lista.getSelectedIndex();
            if (indice >= 0) {
                this.controlador.seleccionarCliente(indice);
            }
        });
        eliminarListado.addActionListener(evento -> {
            if (this.controlador != null) {
                this.controlador.eliminarListado();
            }
        });
    }

    public void actualizarLista(List<String> ids, int indiceSeleccionado) {
        actualizando = true;
        try {
            modeloLista.clear();
            for (String id : ids) {
                modeloLista.addElement(id);
            }
            if (indiceSeleccionado >= 0 && indiceSeleccionado < modeloLista.size()) {
                lista.setSelectedIndex(indiceSeleccionado);
                lista.ensureIndexIsVisible(indiceSeleccionado);
            } else {
                lista.clearSelection();
            }
        } finally {
            actualizando = false;
        }
        actualizarBoton();
    }

    public void setModoEdicion(boolean modoEdicion) {
        this.modoEdicion = modoEdicion;
        lista.setEnabled(!modoEdicion);
        actualizarBoton();
    }

    public void limpiar() {
        actualizando = true;
        try {
            modeloLista.clear();
            lista.clearSelection();
        } finally {
            actualizando = false;
        }
        actualizarBoton();
    }

    private void actualizarBoton() {
        eliminarListado.setEnabled(!modoEdicion && !modeloLista.isEmpty());
    }
}
