
/** DUTS ganados por inscribirse a un evento con recompensa. */
public class RecompensaEvento extends Transaccion {
    private static final long serialVersionUID = 1L;

    public RecompensaEvento(double monto, String nombreEvento) {
        super(monto, "Recompensa por evento: " + nombreEvento);
    }

    @Override
    public double getEfecto() { return getMonto(); }

    @Override
    public String getTipo() { return "Recompensa"; }

    @Override
    public String getContraparte() { return "Evento"; }

    @Override
    public boolean puedeEliminarse() { return false; }
}
