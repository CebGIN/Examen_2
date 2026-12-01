package modelo;

import csvlib.CsvException;
import csvlib.CsvLib;
import csvlib.model.CsvTable;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
    Es la unica clase delmodelo que conoce la libreria y los archivos CSV.
 **/
public final class CsvRepositorioClientes implements RepositorioClientes {

    private final Path rutaClientes;
    private final Path rutaTransacciones;

    public CsvRepositorioClientes(Path rutaClientes, Path rutaTransacciones) {
        this.rutaClientes = rutaClientes;
        this.rutaTransacciones = rutaTransacciones;
    }

    @Override
    public List<Cliente> cargar() {
        CsvLib csvLib = CsvLib.bare();
        try {
            CsvTable tablaClientes = csvLib.load(rutaClientes);
            CsvTable tablaTransacciones = csvLib.load(rutaTransacciones);

            int colNumero = columna(tablaClientes, "numero");
            int colNombres = columna(tablaClientes, "nombres");
            int colApellidos = columna(tablaClientes, "apellidos");
            int colCedula = columna(tablaClientes, "cedula");
            int colTelefono = columna(tablaClientes, "telefono");
            int colCorreo = columna(tablaClientes, "correo");
            int colDireccion = columna(tablaClientes, "direccion");
            int colCiudad = columna(tablaClientes, "ciudad");

            Map<String, Cliente> clientesPorId = new LinkedHashMap<>();
            for (int fila = 0; fila < tablaClientes.rowCount(); fila++) {
                int numero = Integer.parseInt(valor(tablaClientes, fila, colNumero));
                Cliente cliente = new Cliente(
                        numero,
                        valor(tablaClientes, fila, colNombres),
                        valor(tablaClientes, fila, colApellidos),
                        valor(tablaClientes, fila, colCedula),
                        valor(tablaClientes, fila, colTelefono),
                        valor(tablaClientes, fila, colCorreo),
                        valor(tablaClientes, fila, colDireccion),
                        valor(tablaClientes, fila, colCiudad));
                clientesPorId.put(cliente.getId(), cliente);
            }

            int colClienteId = columna(tablaTransacciones, "cliente_id");
            int colFecha = columna(tablaTransacciones, "fecha");
            int colTipo = columna(tablaTransacciones, "tipo");
            int colDescripcion = columna(tablaTransacciones, "descripcion");
            int colMonto = columna(tablaTransacciones, "monto");

            for (int fila = 0; fila < tablaTransacciones.rowCount(); fila++) {
                String clienteId = valor(tablaTransacciones, fila, colClienteId);
                Cliente cliente = clientesPorId.get(clienteId);
                if (cliente == null) {
                    throw new IllegalStateException(
                            "La transaccion de la fila " + (fila + 2)
                                    + " referencia un cliente inexistente: " + clienteId);
                }
                cliente.agregarTransaccion(new Transaccion(
                        valor(tablaTransacciones, fila, colFecha),
                        valor(tablaTransacciones, fila, colTipo),
                        valor(tablaTransacciones, fila, colDescripcion),
                        new BigDecimal(valor(tablaTransacciones, fila, colMonto))));
            }

            return new ArrayList<>(clientesPorId.values());
        } catch (CsvException | NumberFormatException ex) {
            throw new IllegalStateException(
                    "No se pudieron cargar los datos CSV: " + ex.getMessage(), ex);
        }
    }

    private static int columna(CsvTable tabla, String nombre) {
        return tabla.indexOfColumn(nombre).orElseThrow(() -> new IllegalStateException(
                "Falta la columna '" + nombre + "' en el CSV"));
    }

    private static String valor(CsvTable tabla, int fila, int columna) {
        return tabla.getCell(fila, columna).trim();
    }
}
