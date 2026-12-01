
/** Salida de DUTS de la cuenta. */
public class Retiro extends Transaccion {
    private static final long serialVersionUID = 1L;

    public Retiro(double monto, String descripcion) {
        super(monto, descripcion);
    }

    @Override
    public double getEfecto() { return -getMonto(); }

    @Override
    public String getTipo() { return "Retiro"; }
}
