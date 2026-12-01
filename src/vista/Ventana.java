package vista;

import controlador.AccionesControlador;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

public final class Ventana extends JFrame implements VistaClientes {

    private final PanelClientes panelClientes = new PanelClientes();
    private final PanelDetalle panelDetalle = new PanelDetalle();
    private final PanelHistorial panelHistorial = new PanelHistorial();

    public Ventana() {
        super("Clientes y transacciones");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1220, 740);
        setLocationRelativeTo(null);

        JPanel columnas = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridy = 0;
        gbc.weighty = 1;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(8, 8, 8, 8);

        gbc.gridx = 0;
        gbc.weightx = 0.22;
        columnas.add(panelClientes, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.45;
        columnas.add(panelDetalle, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.33;
        columnas.add(panelHistorial, gbc);

        setContentPane(columnas);
    }

    @Override
    public void conectar(AccionesControlador controlador) {
        panelClientes.setControlador(controlador);
        panelDetalle.setControlador(controlador);
        panelHistorial.setControlador(controlador);
    }

    @Override
    public void mostrar() {
        setVisible(true);
    }

    @Override
    public void actualizarLista(List<String> ids, int indiceSeleccionado) {
        panelClientes.actualizarLista(ids, indiceSeleccionado);
    }

    @Override
    public void mostrarDetalle(ClienteVista cliente) {
        panelDetalle.mostrar(cliente);
    }

    @Override
    public void mostrarResumen(ResumenVista resumen) {
        panelDetalle.mostrarResumen(resumen);
    }

    @Override
    public void mostrarHistorial(List<TransaccionVista> transacciones) {
        panelHistorial.mostrarHistorial(transacciones);
    }

    @Override
    public void entrarEdicion(ClienteVista cliente, List<TransaccionVista> transacciones) {
        panelDetalle.mostrar(cliente);
        panelHistorial.mostrarHistorial(transacciones);
        panelDetalle.setModoEdicion(true);
        panelHistorial.setModoEdicion(true);
        panelClientes.setModoEdicion(true);
    }

    @Override
    public void salirEdicion() {
        panelDetalle.setModoEdicion(false);
        panelHistorial.setModoEdicion(false);
        panelClientes.setModoEdicion(false);
    }

    @Override
    public void limpiar() {
        panelClientes.limpiar();
        panelDetalle.limpiar();
        panelHistorial.limpiar();
        panelDetalle.setModoEdicion(false);
        panelHistorial.setModoEdicion(false);
    }

    @Override
    public void habilitarAcciones(boolean habilitar) {
        panelDetalle.setAccionesHabilitadas(habilitar);
    }

    @Override
    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos invalidos",
                JOptionPane.WARNING_MESSAGE);
    }

    @Override
    public boolean confirmar(String mensaje) {
        return JOptionPane.showConfirmDialog(this, mensaje, "Confirmar",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    @Override
    public ClienteVista leerDetalle() {
        return panelDetalle.leerDetalle();
    }

    @Override
    public List<TransaccionVista> leerHistorial() {
        return panelHistorial.leerHistorial();
    }

    @Override
    public void agregarFilaTransaccion() {
        panelHistorial.agregarFilaTransaccion();
    }

    @Override
    public void eliminarFilaTransaccionSeleccionada() {
        panelHistorial.eliminarFilaTransaccionSeleccionada();
    }
}
