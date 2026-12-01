
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.WeekFields;

/**
 * Enum con método abstracto: cada periodo sabe calcular su propia clave de agrupación.
 * Semestre: enero-junio = 1, julio-diciembre = 2.
 */
public enum Periodo {
    SEMANA("Semana") {
        @Override
        public String clave(LocalDate f) {
            WeekFields iso = WeekFields.ISO;
            return String.format("%d-S%02d", f.get(iso.weekBasedYear()), f.get(iso.weekOfWeekBasedYear()));
        }
    },
    MES("Mes") {
        @Override
        public String clave(LocalDate f) {
            return YearMonth.from(f).toString();
        }
    },
    SEMESTRE("Semestre") {
        @Override
        public String clave(LocalDate f) {
            return String.format("%d-%d", f.getYear(), f.getMonthValue() <= 6 ? 1 : 2);
        }
    },
    ANIO("Año") {
        @Override
        public String clave(LocalDate f) {
            return String.valueOf(f.getYear());
        }
    };

    private final String etiqueta;

    Periodo(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /** Devuelve la clave del periodo al que pertenece una fecha. */
    public abstract String clave(LocalDate fecha);

    @Override
    public String toString() {
        return etiqueta;
    }
}
