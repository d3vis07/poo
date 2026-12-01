
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Lógica del dinero digital DUTS: CRUD de movimientos, transferencias y promedios. */
public class ServicioFinanzas {

    public static final double LIMITE_RECARGA = 1000;
    public static final double LIMITE_TRANSFERENCIA = 500;

    private final Repositorio<Persona> personas;

    public ServicioFinanzas(Repositorio<Persona> personas) {
        this.personas = personas;
    }

    /** READ: movimientos del más reciente al más antiguo. */
    public List<Transaccion> movimientos(Estudiante e) {
        List<Transaccion> lista = new ArrayList<>(e.getMovimientos());
        lista.sort(Comparator.comparing(Transaccion::getFecha).reversed());
        return lista;
    }

    /** CREATE: recarga de DUTS. */
    public void recargar(Estudiante e, double monto, String descripcion) throws ReglaNegocioException {
        double m = validarMonto(monto, LIMITE_RECARGA);
        aplicarYGuardar(e, new Recarga(m, limpiar(descripcion, "Recarga")));
    }

    /** CREATE: retiro de DUTS. */
    public void retirar(Estudiante e, double monto, String descripcion) throws ReglaNegocioException {
        double m = validarMonto(monto, Double.MAX_VALUE);
        validarSaldo(e, m);
        aplicarYGuardar(e, new Retiro(m, limpiar(descripcion, "Retiro")));
    }

    /** Envío de DUTS a otro estudiante: se crea un movimiento en cada cuenta. */
    public void transferir(Estudiante origen, String usuarioDestino, double monto, String descripcion)
            throws ReglaNegocioException {
        double m = validarMonto(monto, LIMITE_TRANSFERENCIA);
        String u = usuarioDestino == null ? "" : usuarioDestino.trim().toLowerCase();
        if (u.isEmpty()) {
            throw new ReglaNegocioException("Escribe el usuario del destinatario.");
        }
        if (u.equals(origen.getUsername())) {
            throw new ReglaNegocioException("No puedes enviarte DUTS a ti mismo.");
        }
        Estudiante destino = personas.buscarPorId(u)
                .filter(p -> p instanceof Estudiante)
                .map(p -> (Estudiante) p)
                .orElseThrow(() -> new ReglaNegocioException("No existe un estudiante con el usuario '" + u + "'."));
        validarSaldo(origen, m);
        String desc = limpiar(descripcion, "Transferencia");
        origen.aplicar(new TransferenciaEnviada(m, desc, destino.getUsername()));
        destino.aplicar(new TransferenciaRecibida(m, desc, origen.getUsername()));
        personas.actualizar(origen);
        personas.actualizar(destino);
    }

    /** UPDATE: cambia solo la descripción de un movimiento. */
    public void actualizarDescripcion(Estudiante e, String idMovimiento, String nuevaDescripcion)
            throws ReglaNegocioException {
        Transaccion t = buscar(e, idMovimiento);
        t.setDescripcion(limpiar(nuevaDescripcion, t.getTipo()));
        personas.actualizar(e);
    }

    /** DELETE: elimina un movimiento revirtiendo su efecto en el saldo. */
    public void eliminarMovimiento(Estudiante e, String idMovimiento) throws ReglaNegocioException {
        Transaccion t = buscar(e, idMovimiento);
        if (!t.puedeEliminarse()) {
            throw new ReglaNegocioException("Las transferencias y recompensas no se pueden eliminar.");
        }
        if (e.getSaldo() - t.getEfecto() < 0) {
            throw new ReglaNegocioException("Eliminar este movimiento dejaría el saldo en negativo.");
        }
        e.revertir(t);
        personas.actualizar(e);
    }

    /** Promedios por semana, mes, semestre o año. */
    public Estadisticas.Resumen promedio(Estudiante e, Periodo periodo) {
        return Estadisticas.calcular(e.getMovimientos(), periodo);
    }

    /** Usado por eventos: acredita la recompensa de un evento. */
    public void acreditarRecompensa(Estudiante e, double monto, String nombreEvento) {
        aplicarYGuardar(e, new RecompensaEvento(monto, nombreEvento));
    }

    /** Usado por eventos: devuelve la recompensa al darse de baja (si hay saldo). */
    public void descontarPorBaja(Estudiante e, double monto, String nombreEvento) throws ReglaNegocioException {
        validarSaldo(e, monto);
        aplicarYGuardar(e, new Retiro(monto, "Devolución por baja del evento " + nombreEvento));
    }

    private Transaccion buscar(Estudiante e, String id) throws ReglaNegocioException {
        return e.buscarMovimiento(id)
                .orElseThrow(() -> new ReglaNegocioException("El movimiento no existe."));
    }

    private void aplicarYGuardar(Estudiante e, Transaccion t) {
        e.aplicar(t);
        personas.actualizar(e);
    }

    private static double validarMonto(double monto, double limite) throws ReglaNegocioException {
        double m = Dinero.redondear(monto);
        if (m <= 0) {
            throw new ReglaNegocioException("El monto debe ser mayor que cero.");
        }
        if (m > limite) {
            throw new ReglaNegocioException("El monto supera el límite permitido de " + Dinero.formatear(limite) + ".");
        }
        return m;
    }

    private static void validarSaldo(Estudiante e, double monto) throws ReglaNegocioException {
        if (monto > e.getSaldo()) {
            throw new ReglaNegocioException("Saldo insuficiente. Tu saldo es " + Dinero.formatear(e.getSaldo()) + ".");
        }
    }

    private static String limpiar(String texto, String porDefecto) {
        return texto == null || texto.isBlank() ? porDefecto : texto.trim();
    }
}
