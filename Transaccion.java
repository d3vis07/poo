
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * CLASE ABSTRACTA: movimiento de DUTS.
 * Subclases: Recarga, Retiro, TransferenciaEnviada, TransferenciaRecibida, RecompensaEvento.
 */
public abstract class Transaccion implements Identificable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String id;
    private final LocalDateTime fecha;
    private final double monto;
    private String descripcion;

    protected Transaccion(double monto, String descripcion) {
        this.id = UUID.randomUUID().toString().substring(0, 8);
        this.fecha = LocalDateTime.now();
        this.monto = monto;
        this.descripcion = descripcion == null ? "" : descripcion;
    }

    @Override
    public String getId() { return id; }
    public LocalDateTime getFecha() { return fecha; }
    public double getMonto() { return monto; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    /** Efecto sobre el saldo: positivo suma, negativo resta. */
    public abstract double getEfecto();

    /** Nombre del tipo de movimiento. */
    public abstract String getTipo();

    /** Otra parte involucrada en el movimiento (si existe). */
    public String getContraparte() {
        return "-";
    }

    /** Por defecto se puede eliminar; las transferencias y recompensas no. */
    public boolean puedeEliminarse() {
        return true;
    }
}
