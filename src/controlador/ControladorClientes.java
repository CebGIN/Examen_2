package controlador;

import modelo.Cliente;
import modelo.ModeloClientes;
import modelo.ResumenTransacciones;
import modelo.Transaccion;
import modelo.ValidacionException;
import vista.ClienteVista;
import vista.ResumenVista;
import vista.TransaccionVista;
import vista.VistaClientes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Unico intermediario entre la vista y el modelo.
 */
public final class ControladorClientes implements AccionesControlador {

    private final ModeloClientes modelo;
    private final VistaClientes vista;
    private Cliente copiaEdicion;
    private boolean editando;
    private boolean recalculando;

    public ControladorClientes(ModeloClientes modelo, VistaClientes vista) {
        this.modelo = Objects.requireNonNull(modelo, "modelo");
        this.vista = Objects.requireNonNull(vista, "vista");
    }

    @Override
    public void iniciar() {
        refrescar();
    }

    @Override
    public void seleccionarCliente(int indice) {
        if (editando) {
            return;
        }
        modelo.seleccionar(indice);
        refrescar();
    }

    @Override
    public void eliminarListado() {
        if (editando || !modelo.hayClientes()) {
            return;
        }
        if (!vista.confirmar("Se eliminaran todos los clientes de la lista. Continuar?")) {
            return;
        }
        modelo.eliminarTodos();
        refrescar();
    }

    @Override
    public void borrarSeleccionado() {
        if (editando || !modelo.hayClientes()) {
            return;
        }
        if (!vista.confirmar("Se eliminara el cliente seleccionado. Continuar?")) {
            return;
        }
        modelo.eliminarSeleccionado();
        refrescar();
    }

    @Override
    public void entrarEnEdicion() {
        if (editando || !modelo.hayClientes()) {
            return;
        }
        copiaEdicion = modelo.copiaSeleccionada();
        editando = true;
        vista.entrarEdicion(comoVista(copiaEdicion), comoVistaTransacciones(copiaEdicion));
        vista.mostrarResumen(comoVista(copiaEdicion.resumen()));
    }

    @Override
    public void guardarEdicion() {
        if (!editando) {
            return;
        }
        try {
            ClienteVista detalle = vista.leerDetalle();
            List<TransaccionVista> filas = vista.leerHistorial();

            Cliente actualizado = copiaEdicion.copia();
            actualizado.setNombres(texto(detalle.nombres()));
            actualizado.setApellidos(texto(detalle.apellidos()));
            actualizado.setCedula(texto(detalle.cedula()));
            actualizado.setTelefono(texto(detalle.telefono()));
            actualizado.setCorreo(texto(detalle.correo()));
            actualizado.setDireccion(texto(detalle.direccion()));
            actualizado.setCiudad(texto(detalle.ciudad()));
            actualizado.setTransacciones(comoTransacciones(filas));

            modelo.actualizarSeleccionado(actualizado);
            editando = false;
            copiaEdicion = null;
            vista.salirEdicion();
            refrescar();
        } catch (ValidacionException ex) {
            vista.mostrarError(ex.getMessage());
        }
    }

    @Override
    public void cancelarEdicion() {
        if (!editando) {
            return;
        }
        modelo.restaurarSeleccionado(copiaEdicion);
        editando = false;
        copiaEdicion = null;
        vista.salirEdicion();
        refrescar();
    }

    @Override
    public void anterior() {
        if (editando) {
            return;
        }
        modelo.anterior();
        refrescar();
    }

    @Override
    public void siguiente() {
        if (editando) {
            return;
        }
        modelo.siguiente();
        refrescar();
    }

    @Override
    public void agregarTransaccion() {
        if (editando) {
            vista.agregarFilaTransaccion();
        }
    }

    @Override
    public void eliminarTransaccionSeleccionada() {
        if (editando) {
            vista.eliminarFilaTransaccionSeleccionada();
        }
    }

    @Override
    public void recalcularResumenEdicion() {
        if (!editando || recalculando) {
            return;
        }
        recalculando = true;
        try {
            List<TransaccionVista> filas = vista.leerHistorial();
            BigDecimal ingresos = BigDecimal.ZERO;
            BigDecimal egresos = BigDecimal.ZERO;

            for (TransaccionVista fila : filas) {
                try {
                    BigDecimal monto = new BigDecimal(fila.monto().trim());
                    if ("Ingreso".equalsIgnoreCase(fila.tipo())) {
                        ingresos = ingresos.add(monto);
                    } else if ("Egreso".equalsIgnoreCase(fila.tipo())) {
                        egresos = egresos.add(monto);
                    }
                } catch (RuntimeException ex) {
                    // Mientras se edita, una fila incompleta no debe romper la vista.
                }
            }
            vista.mostrarResumen(new ResumenVista(
                    filas.size(), ingresos, egresos, ingresos.subtract(egresos)));
        } finally {
            recalculando = false;
        }
    }

    private void refrescar() {
        if (!modelo.hayClientes()) {
            vista.actualizarLista(List.of(), -1);
            vista.limpiar();
            vista.habilitarAcciones(false);
            return;
        }

        Cliente cliente = modelo.copiaSeleccionada();
        vista.actualizarLista(modelo.ids(), modelo.indiceSeleccionado());
        vista.mostrarDetalle(comoVista(cliente));
        vista.mostrarHistorial(comoVistaTransacciones(cliente));
        vista.mostrarResumen(comoVista(cliente.resumen()));
        vista.habilitarAcciones(true);
    }

    private List<Transaccion> comoTransacciones(List<TransaccionVista> filas) {
        List<Transaccion> transacciones = new ArrayList<>();
        int numeroFila = 1;
        for (TransaccionVista fila : filas) {
            BigDecimal monto;
            try {
                monto = new BigDecimal(fila.monto().trim());
            } catch (RuntimeException ex) {
                throw new ValidacionException(
                        "El monto de la transaccion " + numeroFila + " no es valido");
            }
            transacciones.add(new Transaccion(
                    texto(fila.fecha()), texto(fila.tipo()),
                    texto(fila.descripcion()), monto));
            numeroFila++;
        }
        return transacciones;
    }

    private ClienteVista comoVista(Cliente cliente) {
        return new ClienteVista(
                cliente.getId(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getCedula(),
                cliente.getTelefono(),
                cliente.getCorreo(),
                cliente.getDireccion(),
                cliente.getCiudad());
    }

    private List<TransaccionVista> comoVistaTransacciones(Cliente cliente) {
        List<TransaccionVista> filas = new ArrayList<>();
        for (Transaccion transaccion : cliente.getTransacciones()) {
            filas.add(new TransaccionVista(
                    transaccion.getFecha(),
                    transaccion.getTipo(),
                    transaccion.getDescripcion(),
                    transaccion.getMonto().toPlainString()));
        }
        return filas;
    }

    private ResumenVista comoVista(ResumenTransacciones resumen) {
        return new ResumenVista(
                resumen.getTotal(),
                resumen.getIngresos(),
                resumen.getEgresos(),
                resumen.getSaldo());
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
