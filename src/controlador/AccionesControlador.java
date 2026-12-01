package controlador;

public interface AccionesControlador {

    void iniciar();

    void seleccionarCliente(int indice);

    void eliminarListado();

    void borrarSeleccionado();

    void entrarEnEdicion();

    void guardarEdicion();

    void cancelarEdicion();

    void anterior();

    void siguiente();

    void agregarTransaccion();

    void eliminarTransaccionSeleccionada();

    void recalcularResumenEdicion();
}
