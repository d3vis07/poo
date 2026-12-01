
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * CLASE ABSTRACTA: base de todos los usuarios del sistema.
 * Implementa las interfaces Identificable y Validable.
 */
public abstract class Persona implements Identificable, Validable, Serializable {
    private static final long serialVersionUID = 1L;

    private final String username;
    private String nombre;
    private String correo;
    private String passwordHash;

    protected Persona(String username, String nombre, String correo, String passwordHash) {
        this.username = username;
        this.nombre = nombre;
        this.correo = correo;
        this.passwordHash = passwordHash;
    }

    @Override
    public String getId() {
        return username;
    }

    public String getUsername() { return username; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    /** Método abstracto: cada subclase define su tipo de cuenta. */
    public abstract String getTipo();

    /** Método abstracto (polimorfismo): cada tipo de cuenta tiene sus opciones de menú. */
    public abstract List<String> getPermisos();

    @Override
    public List<String> validar() {
        List<String> errores = new ArrayList<>();
        if (username == null || username.isBlank()) {
            errores.add("El usuario es obligatorio.");
        }
        if (nombre == null || nombre.isBlank()) {
            errores.add("El nombre es obligatorio.");
        }
        if (correo == null || !correo.matches("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$")) {
            errores.add("El correo no es válido.");
        }
        return errores;
    }

    @Override
    public String toString() {
        return nombre + " (" + username + ")";
    }
}
