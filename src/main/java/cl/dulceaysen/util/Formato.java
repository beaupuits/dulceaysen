package cl.dulceaysen.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Formato de montos en pesos chilenos: $56.000 */
public final class Formato {

    private static final DecimalFormatSymbols SIMBOLOS = new DecimalFormatSymbols(Locale.forLanguageTag("es-CL"));

    private Formato() {
    }

    public static String pesos(int monto) {
        return pesos((long) monto);
    }

    /** Sobrecarga para totales que pueden superar el rango de int. */
    public static String pesos(long monto) {
        DecimalFormat formato = new DecimalFormat("#,##0", SIMBOLOS);
        return "$" + formato.format(monto);
    }
}
