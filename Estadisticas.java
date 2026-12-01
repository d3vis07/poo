
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Calcula promedios de DUTS por periodo (semana, mes, semestre o año).
 * El promedio se calcula sobre los periodos que tuvieron movimientos.
 */
public final class Estadisticas {

    private Estadisticas() {
    }

    public record Resumen(Periodo periodo, int cantidadPeriodos,
                          double promedioIngresos, double promedioGastos,
                          double promedioNeto, Map<String, Double> netoPorPeriodo) {
    }

    public static Resumen calcular(List<Transaccion> movimientos, Periodo periodo) {
        // Clave del periodo -> {total ingresado, total gastado}
        Map<String, double[]> grupos = new TreeMap<>();
        for (Transaccion t : movimientos) {
            String clave = periodo.clave(t.getFecha().toLocalDate());
            double[] acumulado = grupos.computeIfAbsent(clave, k -> new double[2]);
            if (t.getEfecto() >= 0) {
                acumulado[0] += t.getEfecto();
            } else {
                acumulado[1] += -t.getEfecto();
            }
        }

        Map<String, Double> netoPorPeriodo = new LinkedHashMap<>();
        double totalIngresos = 0;
        double totalGastos = 0;
        for (Map.Entry<String, double[]> entrada : grupos.entrySet()) {
            double ingresos = entrada.getValue()[0];
            double gastos = entrada.getValue()[1];
            totalIngresos += ingresos;
            totalGastos += gastos;
            netoPorPeriodo.put(entrada.getKey(), ingresos - gastos);
        }

        int n = grupos.size();
        if (n == 0) {
            return new Resumen(periodo, 0, 0, 0, 0, netoPorPeriodo);
        }
        return new Resumen(periodo, n, totalIngresos / n, totalGastos / n,
                (totalIngresos - totalGastos) / n, netoPorPeriodo);
    }
}
