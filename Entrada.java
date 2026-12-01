
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Convierte y valida los textos que escribe el usuario en los formularios. */
public final class Entrada {

    private Entrada() {
    }

    public static String texto(String valor, String campo) throws ReglaNegocioException {
        if (valor == null || valor.isBlank()) {
            throw new ReglaNegocioException("El campo " + campo + " es obligatorio.");
        }
        return valor.trim();
    }

    public static double decimal(String valor, String campo) throws ReglaNegocioException {
        String limpio = texto(valor, campo).replace(",", ".");
        try {
            double numero = Double.parseDouble(limpio);
            if (!Double.isFinite(numero)) {
                throw new NumberFormatException();
            }
            return Dinero.redondear(numero);
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException("El campo " + campo + " debe ser un número válido.");
        }
    }

    public static int entero(String valor, String campo) throws ReglaNegocioException {
        try {
            return Integer.parseInt(texto(valor, campo));
        } catch (NumberFormatException ex) {
            throw new ReglaNegocioException("El campo " + campo + " debe ser un número entero.");
        }
    }

    public static LocalDate fecha(String valor, String campo) throws ReglaNegocioException {
        try {
            return LocalDate.parse(texto(valor, campo));
        } catch (DateTimeParseException ex) {
            throw new ReglaNegocioException("El campo " + campo + " debe tener el formato aaaa-mm-dd.");
        }
    }
}
