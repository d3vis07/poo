
import java.time.LocalDate;

/** HERENCIA: evento sin recompensa en DUTS. */
public class EventoGeneral extends Evento {
    private static final long serialVersionUID = 1L;

    public EventoGeneral(String nombre, String lugar, LocalDate fecha, int cupo) {
        super(nombre, lugar, fecha, cupo);
    }

    @Override
    public String getTipo() { return "General"; }

    @Override
    public double getRecompensa() { return 0; }
}
