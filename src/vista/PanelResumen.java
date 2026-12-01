package vista;

import java.awt.Color;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class PanelResumen extends JPanel {

    private static final DecimalFormat FORMATO = new DecimalFormat("#,##0.00");

    private final JLabel total = new JLabel();
    private final JLabel ingresos = new JLabel();
    private final JLabel egresos = new JLabel();
    private final JLabel saldo = new JLabel();

    public PanelResumen() {
        setLayout(new GridLayout(4, 1, 0, 4));
        setBorder(BorderFactory.createTitledBorder("Resumen"));
        add(total);
        add(ingresos);
        add(egresos);
        add(saldo);
        limpiar();
    }

    public void mostrar(ResumenVista resumen) {
        if (resumen == null) {
            limpiar();
            return;
        }
        total.setText("Transacciones: " + resumen.total());
        ingresos.setText("Ingresos: Bs. " + formatear(resumen.ingresos()));
        egresos.setText("Egresos: Bs. " + formatear(resumen.egresos()));
        saldo.setText("Saldo: Bs. " + formatear(resumen.saldo()));
        saldo.setForeground(resumen.saldo() != null
                && resumen.saldo().compareTo(BigDecimal.ZERO) < 0
                        ? new Color(170, 0, 0)
                        : new Color(0, 110, 0));
    }

    public void limpiar() {
        total.setText("Transacciones: 0");
        ingresos.setText("Ingresos: Bs. 0,00");
        egresos.setText("Egresos: Bs. 0,00");
        saldo.setText("Saldo: Bs. 0,00");
        saldo.setForeground(Color.BLACK);
    }

    private static String formatear(BigDecimal valor) {
        return FORMATO.format(valor == null ? BigDecimal.ZERO : valor);
    }
}
