
import java.util.List;

/** Registro, ingreso, perfil y cambio de clave. */
public class ServicioCuentas {

    private static final int MIN_CLAVE = 6;
    private final Repositorio<Persona> personas;

    public ServicioCuentas(Repositorio<Persona> personas) {
        this.personas = personas;
        if (personas.listar().isEmpty()) {
            // Administrador inicial: usuario "admin", clave "admin123".
            personas.crear(new Administrador("admin", "Administrador UTS",
                    "admin@uts.edu.co", Seguridad.hash("admin123"), "Eventos"));
        }
    }

    public Persona login(String usuario, String clave) throws ReglaNegocioException {
        String u = Entrada.texto(usuario, "usuario").toLowerCase();
        Persona p = personas.buscarPorId(u)
                .orElseThrow(() -> new ReglaNegocioException("Usuario o clave incorrectos."));
        if (!p.getPasswordHash().equals(Seguridad.hash(clave))) {
            throw new ReglaNegocioException("Usuario o clave incorrectos.");
        }
        return p;
    }

    public Estudiante registrar(String usuario, String nombre, String correo, String programa,
                                int semestre, String clave, String confirmacion)
            throws ReglaNegocioException {
        String u = Entrada.texto(usuario, "usuario").toLowerCase();
        if (!u.matches("[a-z0-9._]{3,20}")) {
            throw new ReglaNegocioException(
                    "El usuario debe tener 3-20 caracteres: letras, números, punto o guion bajo.");
        }
        if (personas.buscarPorId(u).isPresent()) {
            throw new ReglaNegocioException("Ese usuario ya está registrado.");
        }
        if (clave == null || clave.length() < MIN_CLAVE) {
            throw new ReglaNegocioException("La clave debe tener al menos " + MIN_CLAVE + " caracteres.");
        }
        if (!clave.equals(confirmacion)) {
            throw new ReglaNegocioException("Las claves no coinciden.");
        }
        Estudiante e = new Estudiante(u, Entrada.texto(nombre, "nombre"),
                Entrada.texto(correo, "correo"), Seguridad.hash(clave),
                Entrada.texto(programa, "programa"), semestre);
        validar(e);
        personas.crear(e);
        return e;
    }

    public void actualizarPerfil(Persona p, String nombre, String correo) throws ReglaNegocioException {
        String nuevoNombre = Entrada.texto(nombre, "nombre");
        String nuevoCorreo = Entrada.texto(correo, "correo");
        String viejoNombre = p.getNombre();
        String viejoCorreo = p.getCorreo();
        p.setNombre(nuevoNombre);
        p.setCorreo(nuevoCorreo);
        List<String> errores = p.validar();
        if (!errores.isEmpty()) {
            p.setNombre(viejoNombre);
            p.setCorreo(viejoCorreo);
            throw new ReglaNegocioException(String.join("\n", errores));
        }
        personas.actualizar(p);
    }

    public void cambiarClave(Persona p, String actual, String nueva, String confirmacion)
            throws ReglaNegocioException {
        if (!p.getPasswordHash().equals(Seguridad.hash(actual))) {
            throw new ReglaNegocioException("La clave actual no es correcta.");
        }
        if (nueva == null || nueva.length() < MIN_CLAVE) {
            throw new ReglaNegocioException("La nueva clave debe tener al menos " + MIN_CLAVE + " caracteres.");
        }
        if (!nueva.equals(confirmacion)) {
            throw new ReglaNegocioException("La confirmación no coincide con la nueva clave.");
        }
        p.setPasswordHash(Seguridad.hash(nueva));
        personas.actualizar(p);
    }

    private static void validar(Persona p) throws ReglaNegocioException {
        List<String> errores = p.validar();
        if (!errores.isEmpty()) {
            throw new ReglaNegocioException(String.join("\n", errores));
        }
    }
}
