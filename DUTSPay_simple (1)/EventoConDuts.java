
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** HERENCIA: evento que entrega DUTS a quien se inscribe. */
public class EventoConDuts extends Evento {
    private static final long serialVersionUID = 1L;

    private double duts;

    public EventoConDuts(String nombre, String lugar, LocalDate fecha, int cupo, double duts) {
        super(nombre, lugar, fecha, cupo);
        this.duts = duts;
    }

    public void setDuts(double duts) { this.duts = duts; }

    @Override
    public String getTipo() { return "Con DUTS"; }

    @Override
    public double getRecompensa() { return duts; }

    @Override
    public List<String> validar() {
        List<String> errores = new ArrayList<>(super.validar());
        if (duts <= 0) errores.add("La recompensa en DUTS debe ser mayor a cero.");
        return errores;
    }
}
