package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cliente del sistema. El numero es interno e inmutable; el identificador
 * visible se construye como #NNNN-CEDULA.
 */
public final class Cliente {

    private final int numero;
    private String nombres;
    private String apellidos;
    private String cedula;
    private String telefono;
    private String correo;
    private String direccion;
    private String ciudad;
    private List<Transaccion> transacciones = new ArrayList<>();

    public Cliente(int numero, String nombres, String apellidos, String cedula,
            String telefono, String correo, String direccion, String ciudad) {
        this.numero = numero;
        this.nombres = texto(nombres);
        this.apellidos = texto(apellidos);
        this.cedula = texto(cedula);
        this.telefono = texto(telefono);
        this.correo = texto(correo);
        this.direccion = texto(direccion);
        this.ciudad = texto(ciudad);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor;
    }

    public int getNumero() {
        return numero;
    }

    public String getId() {
        return String.format("#%04d-%s", numero, cedula);
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = texto(nombres);
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = texto(apellidos);
    }

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = texto(cedula);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = texto(telefono);
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = texto(correo);
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = texto(direccion);
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        this.ciudad = texto(ciudad);
    }

    public List<Transaccion> getTransacciones() {
        return Collections.unmodifiableList(transacciones);
    }

    public void setTransacciones(List<Transaccion> nuevas) {
        this.transacciones = new ArrayList<>();
        if (nuevas != null) {
            for (Transaccion transaccion : nuevas) {
                if (transaccion != null) {
                    this.transacciones.add(transaccion.copia());
                }
            }
        }
    }

    public void agregarTransaccion(Transaccion transaccion) {
        if (transaccion != null) {
            transacciones.add(transaccion);
        }
    }

    public ResumenTransacciones resumen() {
        return ResumenTransacciones.calcular(transacciones);
    }

    /** Copia profunda, incluido el historial. */
    public Cliente copia() {
        Cliente copia = new Cliente(numero, nombres, apellidos, cedula,
                telefono, correo, direccion, ciudad);
        copia.setTransacciones(transacciones);
        return copia;
    }

    /**
     * Copia los datos editables de otro cliente. El numero consecutivo no se
     * modifica nunca.
     */
    public void copiarDesde(Cliente otro) {
        this.nombres = texto(otro.nombres);
        this.apellidos = texto(otro.apellidos);
        this.cedula = texto(otro.cedula);
        this.telefono = texto(otro.telefono);
        this.correo = texto(otro.correo);
        this.direccion = texto(otro.direccion);
        this.ciudad = texto(otro.ciudad);
        setTransacciones(otro.transacciones);
    }
}
