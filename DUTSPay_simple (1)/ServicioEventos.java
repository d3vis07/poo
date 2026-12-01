
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

/** CRUD de eventos e inscripciones (con o sin recompensa en DUTS). */
public class ServicioEventos {

    private static final String CON_DUTS = "Con DUTS";
    private final Repositorio<Evento> eventos;
    private final ServicioFinanzas finanzas;

    public ServicioEventos(Repositorio<Evento> eventos, ServicioFinanzas finanzas) {
        this.eventos = eventos;
        this.finanzas = finanzas;
        sembrarSiVacio();
    }

    private void sembrarSiVacio() {
        if (!eventos.listar().isEmpty()) {
            return;
        }
        eventos.crear(new EventoGeneral("Torneo de ajedrez UTS", "Bienestar universitario",
                LocalDate.now().plusDays(10), 30));
        eventos.crear(new EventoConDuts("Feria de emprendimiento", "Auditorio principal",
                LocalDate.now().plusDays(15), 50, 20));
        eventos.crear(new EventoConDuts("Charla de ciberseguridad", "Sala 301",
                LocalDate.now().plusDays(5), 40, 10));
        eventos.crear(new EventoGeneral("Jornada de voluntariado", "Campus Santander",
                LocalDate.now().plusDays(20), 25));
    }

    /** READ: todos los eventos ordenados por fecha. */
    public List<Evento> listar() {
        return eventos.listar().stream().sorted(Comparator.comparing(Evento::getFecha)).toList();
    }

    /** READ: eventos donde se pueden ganar DUTS. */
    public List<Evento> listarConRecompensa() {
        return listar().stream().filter(ev -> ev.getRecompensa() > 0).toList();
    }

    /** CREATE */
    public Evento crear(String tipo, String nombre, String lugar, String fecha, String cupo, String duts)
            throws ReglaNegocioException {
        String n = Entrada.texto(nombre, "nombre");
        String l = Entrada.texto(lugar, "lugar");
        LocalDate f = Entrada.fecha(fecha, "fecha");
        int c = Entrada.entero(cupo, "cupo");
        Evento ev = CON_DUTS.equals(tipo)
                ? new EventoConDuts(n, l, f, c, Entrada.decimal(duts, "DUTS de recompensa"))
                : new EventoGeneral(n, l, f, c);
        List<String> errores = ev.validar();
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(String.join("\n", errores));
        }
        eventos.crear(ev);
        return ev;
    }

    /** UPDATE: el tipo del evento no cambia. */
    public void actualizar(String id, String nombre, String lugar, String fecha, String cupo, String duts)
            throws ReglaNegocioException {
        Evento ev = buscar(id);
        String n = Entrada.texto(nombre, "nombre");
        String l = Entrada.texto(lugar, "lugar");
        LocalDate f = Entrada.fecha(fecha, "fecha");
        int c = Entrada.entero(cupo, "cupo");
        if (c <= 0 || c < ev.getInscritos().size()) {
            throw new ReglaNegocioException("El cupo debe ser mayor a cero y no puede ser menor a los inscritos ("
                    + ev.getInscritos().size() + ").");
        }
        double recompensa = 0;
        if (ev instanceof EventoConDuts) {
            recompensa = Entrada.decimal(duts, "DUTS de recompensa");
            if (recompensa <= 0) {
                throw new ReglaNegocioException("La recompensa en DUTS debe ser mayor a cero.");
            }
        }
        ev.setNombre(n);
        ev.setLugar(l);
        ev.setFecha(f);
        ev.setCupo(c);
        if (ev instanceof EventoConDuts ecd) {
            ecd.setDuts(recompensa);
        }
        eventos.actualizar(ev);
    }

    /** DELETE */
    public void eliminar(String id) {
        eventos.eliminar(id);
    }

    /** Inscripción: si el evento tiene recompensa, se acreditan los DUTS. */
    public void inscribirse(Estudiante e, Evento ev) throws ReglaNegocioException {
        if (ev.estaInscrito(e.getUsername())) {
            throw new ReglaNegocioException("Ya estás inscrito en este evento.");
        }
        if (ev.cuposDisponibles() <= 0) {
            throw new ReglaNegocioException("No hay cupos disponibles.");
        }
        if (ev.getFecha().isBefore(LocalDate.now())) {
            throw new ReglaNegocioException("Este evento ya finalizó.");
        }
        ev.inscribir(e.getUsername());
        eventos.actualizar(ev);
        if (ev.getRecompensa() > 0) {
            finanzas.acreditarRecompensa(e, ev.getRecompensa(), ev.getNombre());
        }
    }

    /** Baja: si el evento dio recompensa, se descuenta; no se puede si ya se gastó. */
    public void darseDeBaja(Estudiante e, Evento ev) throws ReglaNegocioException {
        if (!ev.estaInscrito(e.getUsername())) {
            throw new ReglaNegocioException("No estás inscrito en este evento.");
        }
        if (ev.getRecompensa() > 0) {
            finanzas.descontarPorBaja(e, ev.getRecompensa(), ev.getNombre());
        }
        ev.desinscribir(e.getUsername());
        eventos.actualizar(ev);
    }

    private Evento buscar(String id) throws ReglaNegocioException {
        return eventos.buscarPorId(id)
                .orElseThrow(() -> new ReglaNegocioException("El evento no existe."));
    }
}
