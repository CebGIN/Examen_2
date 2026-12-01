package vista;

import controlador.AccionesControlador;

import java.util.List;

/**
 * Contrato que el controlador usa para pintar la vista. La vista no conoce
 * clases del modelo.
 */
public interface VistaClientes {

    void conectar(AccionesControlador controlador);

    void mostrar();

    void actualizarLista(List<String> ids, int indiceSeleccionado);

    void mostrarDetalle(ClienteVista cliente);

    void mostrarResumen(ResumenVista resumen);

    void mostrarHistorial(List<TransaccionVista> transacciones);

    void entrarEdicion(ClienteVista cliente, List<TransaccionVista> transacciones);

    void salirEdicion();

    void limpiar();

    void habilitarAcciones(boolean habilitar);

    void mostrarError(String mensaje);

    boolean confirmar(String mensaje);

    ClienteVista leerDetalle();

    List<TransaccionVista> leerHistorial();

    void agregarFilaTransaccion();

    void eliminarFilaTransaccionSeleccionada();
}
