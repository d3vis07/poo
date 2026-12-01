
import java.util.Locale;

/** Redondeo y formato de montos en DUTS. */
public final class Dinero {

    private static final Locale ES_CO = Locale.forLanguageTag("es-CO");

    private Dinero() {
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static String formatear(double valor) {
        return String.format(ES_CO, "%,.2f DUTS", valor);
    }
}
