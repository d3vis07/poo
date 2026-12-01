
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/** HERENCIA: Estudiante es una Persona que tiene saldo y movimientos de DUTS. */
public class Estudiante extends Persona {
    private static final long serialVersionUID = 1L;

    private final String programa;
    private int semestre;
    private double saldo;
    private final List<Transaccion> movimientos = new ArrayList<>();

    public Estudiante(String username, String nombre, String correo, String passwordHash,
                      String programa, int semestre) {
        super(username, nombre, correo, passwordHash);
        this.programa = programa;
        this.semestre = semestre;
    }

    public String getPrograma() { return programa; }
    public int getSemestre() { return semestre; }
    public void setSemestre(int semestre) { this.semestre = semestre; }
    public double getSaldo() { return saldo; }

    public List<Transaccion> getMovimientos() {
        return Collections.unmodifiableList(movimientos);
    }

    /** Registra un movimiento y ajusta el saldo según su efecto (polimorfismo). */
    public void aplicar(Transaccion t) {
        movimientos.add(t);
        saldo = Dinero.redondear(saldo + t.getEfecto());
    }

    /** Quita un movimiento y revierte su efecto sobre el saldo. */
    public void revertir(Transaccion t) {
        if (movimientos.remove(t)) {
            saldo = Dinero.redondear(saldo - t.getEfecto());
        }
    }

    public Optional<Transaccion> buscarMovimiento(String id) {
        return movimientos.stream().filter(t -> t.getId().equals(id)).findFirst();
    }

    @Override
    public String getTipo() {
        return "Estudiante";
    }

    @Override
    public List<String> getPermisos() {
        return List.of("Inicio", "Mis DUTS", "Enviar DUTS", "Promedios", "Eventos", "Perfil");
    }

    @Override
    public List<String> validar() {
        List<String> errores = new ArrayList<>(super.validar());
        if (programa == null || programa.isBlank()) {
            errores.add("El programa es obligatorio.");
        }
        if (semestre < 1 || semestre > 12) {
            errores.add("El semestre debe estar entre 1 y 12.");
        }
        return errores;
    }
}
