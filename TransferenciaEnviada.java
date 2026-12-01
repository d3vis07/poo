
/** DUTS enviados a otro estudiante. */
public class TransferenciaEnviada extends Transaccion {
    private static final long serialVersionUID = 1L;

    private final String destino;

    public TransferenciaEnviada(double monto, String descripcion, String destino) {
        super(monto, descripcion);
        this.destino = destino;
    }

    @Override
    public double getEfecto() { return -getMonto(); }

    @Override
    public String getTipo() { return "Transferencia enviada"; }

    @Override
    public String getContraparte() { return "Para: " + destino; }

    @Override
    public boolean puedeEliminarse() { return false; }
}
