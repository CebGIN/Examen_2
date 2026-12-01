package modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Estado de la aplicacion en memoria. No conoce Swing ni CSV: recibe un
 * repositorio que le entrega la lista inicial de clientes.
 */
public final class ModeloClientes {

    private static final Pattern CEDULA = Pattern.compile("^([VEJP])-?(\\d{6,9})$",
            Pattern.CASE_INSENSITIVE);

    private final RepositorioClientes repositorio;
    private List<Cliente> clientes;
    private int indiceSeleccionado;

    public ModeloClientes(RepositorioClientes repositorio) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio");
        cargar();
    }

    public void cargar() {
        clientes = new ArrayList<>(repositorio.cargar());
        indiceSeleccionado = clientes.isEmpty() ? -1 : 0;
    }

    public boolean hayClientes() {
        return !clientes.isEmpty();
    }

    public int cantidad() {
        return clientes.size();
    }

    public int indiceSeleccionado() {
        return indiceSeleccionado;
    }

    public List<String> ids() {
        List<String> ids = new ArrayList<>(clientes.size());
        for (Cliente cliente : clientes) {
            ids.add(cliente.getId());
        }
        return ids;
    }

    public Cliente copiaSeleccionada() {
        return seleccionado().copia();
    }

    public ResumenTransacciones resumenSeleccionado() {
        return seleccionado().resumen();
    }

    private Cliente seleccionado() {
        if (indiceSeleccionado < 0 || indiceSeleccionado >= clientes.size()) {
            throw new IllegalStateException("No hay un cliente seleccionado");
        }
        return clientes.get(indiceSeleccionado);
    }

    public void seleccionar(int indice) {
        if (indice >= 0 && indice < clientes.size()) {
            indiceSeleccionado = indice;
        }
    }

    public void siguiente() {
        if (clientes.isEmpty()) {
            indiceSeleccionado = -1;
            return;
        }
        if (indiceSeleccionado < 0) {
            indiceSeleccionado = 0;
        } else {
            indiceSeleccionado = (indiceSeleccionado + 1) % clientes.size();
        }
    }

    public void anterior() {
        if (clientes.isEmpty()) {
            indiceSeleccionado = -1;
            return;
        }
        if (indiceSeleccionado < 0) {
            indiceSeleccionado = clientes.size() - 1;
        } else {
            indiceSeleccionado = (indiceSeleccionado - 1 + clientes.size()) % clientes.size();
        }
    }

    public void eliminarSeleccionado() {
        if (indiceSeleccionado < 0) {
            return;
        }
        clientes.remove(indiceSeleccionado);
        if (clientes.isEmpty()) {
            indiceSeleccionado = -1;
        } else if (indiceSeleccionado >= clientes.size()) {
            indiceSeleccionado = clientes.size() - 1;
        }
    }

    public void eliminarTodos() {
        clientes.clear();
        indiceSeleccionado = -1;
    }

    /**
     * Valida y reemplaza los datos del cliente seleccionado. El numero
     * consecutivo del cliente original nunca cambia.
     */
    public void actualizarSeleccionado(Cliente actualizado) {
        if (actualizado == null) {
            throw new ValidacionException("No hay datos para guardar");
        }
        validar(actualizado, indiceSeleccionado);
        seleccionado().copiarDesde(actualizado);
    }

    public void restaurarSeleccionado(Cliente copia) {
        if (copia != null && indiceSeleccionado >= 0) {
            seleccionado().copiarDesde(copia);
        }
    }

    private void validar(Cliente cliente, int indiceExcluido) {
        if (cliente.getNombres().isBlank()) {
            throw new ValidacionException("Los nombres son obligatorios");
        }
        if (cliente.getApellidos().isBlank()) {
            throw new ValidacionException("Los apellidos son obligatorios");
        }
        cliente.setCedula(normalizarCedula(cliente.getCedula()));

        for (int i = 0; i < clientes.size(); i++) {
            if (i != indiceExcluido
                    && clientes.get(i).getCedula().equalsIgnoreCase(cliente.getCedula())) {
                throw new ValidacionException(
                        "Ya existe otro cliente con la cedula " + cliente.getCedula());
            }
        }

        int numeroFila = 1;
        for (Transaccion transaccion : cliente.getTransacciones()) {
            if (transaccion.getFecha().isBlank()) {
                throw new ValidacionException(
                        "La transaccion " + numeroFila + " no tiene fecha");
            }
            try {
                LocalDate.parse(transaccion.getFecha());
            } catch (DateTimeParseException ex) {
                throw new ValidacionException("La fecha de la transaccion " + numeroFila
                        + " no es valida. Use el formato AAAA-MM-DD");
            }
            if (!transaccion.esIngreso() && !transaccion.esEgreso()) {
                throw new ValidacionException("El tipo de la transaccion " + numeroFila
                        + " debe ser Ingreso o Egreso");
            }
            if (transaccion.getDescripcion().isBlank()) {
                throw new ValidacionException(
                        "La transaccion " + numeroFila + " no tiene descripcion");
            }
            if (transaccion.getMonto() == null
                    || transaccion.getMonto().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidacionException("El monto de la transaccion " + numeroFila
                        + " debe ser mayor que cero");
            }
            numeroFila++;
        }
    }

    /**
     * Acepta V-12345678, E12345678 o solo digitos (se asume V).
     */
    public static String normalizarCedula(String valor) {
        if (valor == null || valor.isBlank()) {
            throw new ValidacionException("La cedula es obligatoria");
        }
        String limpio = valor.trim().toUpperCase(Locale.ROOT).replace(" ", "");
        if (limpio.matches("\\d{6,9}")) {
            limpio = "V-" + limpio;
        }
        Matcher matcher = CEDULA.matcher(limpio);
        if (!matcher.matches()) {
            throw new ValidacionException(
                    "La cedula no es valida. Use el formato V-12345678, E-12345678, etc.");
        }
        return matcher.group(1).toUpperCase(Locale.ROOT) + "-" + matcher.group(2);
    }
}
