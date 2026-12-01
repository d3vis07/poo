
/** DUTS recibidos de otro estudiante. */
public class TransferenciaRecibida extends Transaccion {
    private static final long serialVersionUID = 1L;

    private final String origen;

    public TransferenciaRecibida(double monto, String descripcion, String origen) {
        super(monto, descripcion);
        this.origen = origen;
    }

    @Override
    public double getEfecto() { return getMonto(); }

    @Override
    public String getTipo() { return "Transferencia recibida"; }

    @Override
    public String getContraparte() { return "De: " + origen; }

    @Override
    public boolean puedeEliminarse() { return false; }
}
