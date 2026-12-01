package vista;

import controlador.AccionesControlador;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class PanelDetalle extends JPanel {

    private final JTextField campoId = campo();
    private final JTextField campoNombres = campo();
    private final JTextField campoApellidos = campo();
    private final JTextField campoCedula = campo();
    private final JTextField campoTelefono = campo();
    private final JTextField campoCorreo = campo();
    private final JTextField campoDireccion = campo();
    private final JTextField campoCiudad = campo();

    private final JButton borrar = new JButton("Borrar");
    private final JButton actualizar = new JButton("Actualizar");
    private final JButton atras = new JButton("Atras");
    private final JButton siguiente = new JButton("Siguiente");
    private final JButton guardar = new JButton("Guardar");
    private final JButton cancelar = new JButton("Cancelar");
    private final JPanel filaEdicion = new JPanel(new GridLayout(1, 2, 6, 6));
    private final PanelResumen resumen = new PanelResumen();

    private AccionesControlador controlador;
    private boolean hayCliente;
    private boolean modoEdicion;

    public PanelDetalle() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createTitledBorder("Detalle del cliente"));
        add(crearFormulario(), BorderLayout.CENTER);
        add(crearPie(), BorderLayout.SOUTH);
        limpiar();
        setModoEdicion(false);
    }

    public void setControlador(AccionesControlador controlador) {
        this.controlador = controlador;
        borrar.addActionListener(e -> accion(c -> c.borrarSeleccionado()));
        actualizar.addActionListener(e -> accion(c -> c.entrarEnEdicion()));
        atras.addActionListener(e -> accion(c -> c.anterior()));
        siguiente.addActionListener(e -> accion(c -> c.siguiente()));
        guardar.addActionListener(e -> accion(c -> c.guardarEdicion()));
        cancelar.addActionListener(e -> accion(c -> c.cancelarEdicion()));
    }

    private JPanel crearFormulario() {
        JPanel formulario = new JPanel(new GridBagLayout());
        agregarCampo(formulario, "ID", campoId, 0);
        agregarCampo(formulario, "Nombres", campoNombres, 1);
        agregarCampo(formulario, "Apellidos", campoApellidos, 2);
        agregarCampo(formulario, "Cedula", campoCedula, 3);
        agregarCampo(formulario, "Telefono", campoTelefono, 4);
        agregarCampo(formulario, "Correo", campoCorreo, 5);
        agregarCampo(formulario, "Direccion", campoDireccion, 6);
        agregarCampo(formulario, "Ciudad", campoCiudad, 7);
        return formulario;
    }

    private static void agregarCampo(JPanel panel, String etiqueta,
            JTextField componente, int fila) {
        GridBagConstraints etiquetaGbc = new GridBagConstraints();
        etiquetaGbc.gridx = 0;
        etiquetaGbc.gridy = fila;
        etiquetaGbc.anchor = GridBagConstraints.WEST;
        etiquetaGbc.insets = new Insets(3, 4, 3, 8);
        panel.add(new JLabel(etiqueta), etiquetaGbc);

        GridBagConstraints campoGbc = new GridBagConstraints();
        campoGbc.gridx = 1;
        campoGbc.gridy = fila;
        campoGbc.weightx = 1;
        campoGbc.fill = GridBagConstraints.HORIZONTAL;
        campoGbc.insets = new Insets(3, 0, 3, 4);
        panel.add(componente, campoGbc);
    }

    private JPanel crearPie() {
        JPanel pie = new JPanel(new GridLayout(1, 2, 8, 0));

        JPanel acciones = new JPanel();
        acciones.setLayout(new BoxLayout(acciones, BoxLayout.Y_AXIS));

        JPanel filaSuperior = new JPanel(new GridLayout(1, 2, 6, 6));
        filaSuperior.add(borrar);
        filaSuperior.add(actualizar);

        JPanel filaNavegacion = new JPanel(new GridLayout(1, 2, 6, 6));
        filaNavegacion.add(atras);
        filaNavegacion.add(siguiente);

        filaEdicion.add(guardar);
        filaEdicion.add(cancelar);
        filaEdicion.setVisible(false);

        acciones.add(filaSuperior);
        acciones.add(filaNavegacion);
        acciones.add(filaEdicion);

        pie.add(acciones);
        pie.add(resumen);
        return pie;
    }

    public void mostrar(ClienteVista cliente) {
        if (cliente == null) {
            limpiar();
            return;
        }
        hayCliente = true;
        campoId.setText(cliente.id());
        campoNombres.setText(cliente.nombres());
        campoApellidos.setText(cliente.apellidos());
        campoCedula.setText(cliente.cedula());
        campoTelefono.setText(cliente.telefono());
        campoCorreo.setText(cliente.correo());
        campoDireccion.setText(cliente.direccion());
        campoCiudad.setText(cliente.ciudad());
        actualizarBotones();
    }

    public void limpiar() {
        hayCliente = false;
        campoId.setText("");
        campoNombres.setText("");
        campoApellidos.setText("");
        campoCedula.setText("");
        campoTelefono.setText("");
        campoCorreo.setText("");
        campoDireccion.setText("");
        campoCiudad.setText("");
        resumen.limpiar();
        actualizarBotones();
    }

    public void mostrarResumen(ResumenVista datos) {
        resumen.mostrar(datos);
    }

    public void setModoEdicion(boolean modoEdicion) {
        this.modoEdicion = modoEdicion;
        campoId.setEditable(false);
        campoNombres.setEditable(modoEdicion);
        campoApellidos.setEditable(modoEdicion);
        campoCedula.setEditable(modoEdicion);
        campoTelefono.setEditable(modoEdicion);
        campoCorreo.setEditable(modoEdicion);
        campoDireccion.setEditable(modoEdicion);
        campoCiudad.setEditable(modoEdicion);
        filaEdicion.setVisible(modoEdicion);
        actualizarBotones();
        revalidate();
        repaint();
        if (modoEdicion) {
            campoNombres.requestFocusInWindow();
        }
    }

    public void setAccionesHabilitadas(boolean habilitar) {
        hayCliente = habilitar;
        actualizarBotones();
    }

    public ClienteVista leerDetalle() {
        return new ClienteVista(
                campoId.getText().trim(),
                campoNombres.getText().trim(),
                campoApellidos.getText().trim(),
                campoCedula.getText().trim(),
                campoTelefono.getText().trim(),
                campoCorreo.getText().trim(),
                campoDireccion.getText().trim(),
                campoCiudad.getText().trim());
    }

    private void actualizarBotones() {
        boolean normal = hayCliente && !modoEdicion;
        borrar.setEnabled(normal);
        actualizar.setEnabled(normal);
        atras.setEnabled(normal);
        siguiente.setEnabled(normal);
        guardar.setEnabled(modoEdicion);
        cancelar.setEnabled(modoEdicion);
    }

    private void accion(java.util.function.Consumer<AccionesControlador> llamada) {
        if (controlador != null) {
            llamada.accept(controlador);
        }
    }

    private static JTextField campo() {
        JTextField campo = new JTextField();
        campo.setEditable(false);
        return campo;
    }
}
