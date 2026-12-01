package vista;

import java.math.BigDecimal;

public record ResumenVista(
        int total,
        BigDecimal ingresos,
        BigDecimal egresos,
        BigDecimal saldo) {
}
