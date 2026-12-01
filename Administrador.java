
import java.util.List;

/** HERENCIA: Administrador es una Persona con permisos para gestionar eventos. */
public class Administrador extends Persona {
    private static final long serialVersionUID = 1L;

    private final String area;

    public Administrador(String username, String nombre, String correo, String passwordHash, String area) {
        super(username, nombre, correo, passwordHash);
        this.area = area;
    }

    public String getArea() {
        return area;
    }

    @Override
    public String getTipo() {
        return "Administrador";
    }

    @Override
    public List<String> getPermisos() {
        return List.of("Inicio", "Gestionar eventos", "Perfil");
    }
}
