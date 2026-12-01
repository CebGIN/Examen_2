package modelo;

import java.math.BigDecimal;
import java.util.List;

public final class ResumenTransacciones {

    private final int total;
    private final BigDecimal ingresos;
    private final BigDecimal egresos;

    private ResumenTransacciones(int total, BigDecimal ingresos, BigDecimal egresos) {
        this.total = total;
        this.ingresos = ingresos;
        this.egresos = egresos;
    }

    public static ResumenTransacciones calcular(List<Transaccion> transacciones) {
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal egresos = BigDecimal.ZERO;
        int total = 0;

        if (transacciones != null) {
            for (Transaccion transaccion : transacciones) {
                if (transaccion == null) {
                    continue;
                }
                total++;
                if (transaccion.esIngreso()) {
                    ingresos = ingresos.add(transaccion.getMonto());
                } else if (transaccion.esEgreso()) {
                    egresos = egresos.add(transaccion.getMonto());
                }
            }
        }
        return new ResumenTransacciones(total, ingresos, egresos);
    }

    public static ResumenTransacciones vacio() {
        return new ResumenTransacciones(0, BigDecimal.ZERO, BigDecimal.ZERO);
    }

    public int getTotal() {
        return total;
    }

    public BigDecimal getIngresos() {
        return ingresos;
    }

    public BigDecimal getEgresos() {
        return egresos;
    }

    public BigDecimal getSaldo() {
        return ingresos.subtract(egresos);
    }
}
