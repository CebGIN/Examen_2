package modelo;

import java.math.BigDecimal;

public final class Transaccion {

    private final String fecha;
    private final String tipo;
    private final String descripcion;
    private final BigDecimal monto;

    public Transaccion(String fecha, String tipo, String descripcion, BigDecimal monto) {
        this.fecha = fecha == null ? "" : fecha;
        this.tipo = tipo == null ? "" : tipo;
        this.descripcion = descripcion == null ? "" : descripcion;
        this.monto = monto == null ? BigDecimal.ZERO : monto;
    }

    public String getFecha() {
        return fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public boolean esIngreso() {
        return "Ingreso".equalsIgnoreCase(tipo);
    }

    public boolean esEgreso() {
        return "Egreso".equalsIgnoreCase(tipo);
    }

    public Transaccion copia() {
        return new Transaccion(fecha, tipo, descripcion, monto);
    }
}
