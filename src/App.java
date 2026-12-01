import config.RutasProyecto;
import controlador.ControladorClientes;
import modelo.CsvRepositorioClientes;
import modelo.ModeloClientes;
import modelo.RepositorioClientes;
import vista.Ventana;

import javax.swing.JOptionPane;
import javax.swing.UIManager;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

public final class App {

    private App() {
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());

            RepositorioClientes repositorio = new CsvRepositorioClientes(
                    RutasProyecto.datos("clientes.csv"),
                    RutasProyecto.datos("transacciones.csv"));
            ModeloClientes modelo = new ModeloClientes(repositorio);
            Ventana vista = new Ventana();
            ControladorClientes controlador = new ControladorClientes(modelo, vista);

            vista.conectar(controlador);
            controlador.iniciar();
            vista.mostrar();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "No se pudo iniciar la aplicacion.\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
