
/** Ingreso de DUTS a la cuenta. */
public class Recarga extends Transaccion {
    private static final long serialVersionUID = 1L;

    public Recarga(double monto, String descripcion) {
        super(monto, descripcion);
    }

    @Override
    public double getEfecto() { return getMonto(); }

    @Override
    public String getTipo() { return "Recarga"; }
}
