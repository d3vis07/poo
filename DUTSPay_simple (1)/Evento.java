
import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/** CLASE ABSTRACTA: evento de la UTS. Subclases: EventoGeneral y EventoConDuts. */
public abstract class Evento implements Identificable, Validable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private String nombre;
    private String lugar;
    private LocalDate fecha;
    private int cupo;
    private final List<String> inscritos = new ArrayList<>();

    protected Evento(String nombre, String lugar, LocalDate fecha, int cupo) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.nombre = nombre;
        this.lugar = lugar;
        this.fecha = fecha;
        this.cupo = cupo;
    }

    @Override
    public String getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getCupo() { return cupo; }
    public void setCupo(int cupo) { this.cupo = cupo; }

    public List<String> getInscritos() {
        return Collections.unmodifiableList(inscritos);
    }

    public boolean estaInscrito(String username) {
        return inscritos.contains(username);
    }

    public void inscribir(String username) {
        if (!inscritos.contains(username)) {
            inscritos.add(username);
        }
    }

    public void desinscribir(String username) {
        inscritos.remove(username);
    }

    public int cuposDisponibles() {
        return cupo - inscritos.size();
    }

    /** Polimorfismo: cada tipo de evento define su tipo y su recompensa. */
    public abstract String getTipo();
    public abstract double getRecompensa();

    @Override
    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        if (nombre == null || nombre.isBlank()) errores.add("El nombre del evento es obligatorio.");
        if (lugar == null || lugar.isBlank()) errores.add("El lugar es obligatorio.");
        if (fecha == null) errores.add("La fecha es obligatoria.");
        if (cupo <= 0) errores.add("El cupo debe ser mayor a cero.");
        if (cupo < inscritos.size()) {
            errores.add("El cupo no puede ser menor a los inscritos actuales (" + inscritos.size() + ").");
        }
        return errores;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
