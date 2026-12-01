
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.io.IOException;
import java.nio.file.Path;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Perfil del usuario: ver y editar datos, cambiar clave y mantenimiento de respaldo. */
public class PanelPerfil extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Persona persona;
    private final JTextField txtUsuario = new JTextField(20);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtCorreo = new JTextField(20);
    private final JTextField txtPrograma = new JTextField(20);
    private final JTextField txtSemestre = new JTextField(20);
    private final JPasswordField txtActual = new JPasswordField(20);
    private final JPasswordField txtNueva = new JPasswordField(20);
    private final JPasswordField txtConfirmar = new JPasswordField(20);

    public PanelPerfil(Aplicacion app, Persona persona) {
        super(new BorderLayout(10, 10));
        this.app = app;
        this.persona = persona;
        setBorder(new EmptyBorder(12, 12, 12, 12));

        txtUsuario.setEditable(false);
        txtPrograma.setEditable(false);
        txtSemestre.setEditable(false);

        JPanel datos = new JPanel(new GridLayout(0, 2, 8, 8));
        UiUtil.fila(datos, "Usuario:", txtUsuario);
        UiUtil.fila(datos, "Nombre:", txtNombre);
        UiUtil.fila(datos, "Correo:", txtCorreo);
        if (persona instanceof Estudiante) {
            UiUtil.fila(datos, "Programa:", txtPrograma);
            UiUtil.fila(datos, "Semestre:", txtSemestre);
        }

        JPanel clave = new JPanel(new GridLayout(0, 2, 8, 8));
        UiUtil.fila(clave, "Clave actual:", txtActual);
        UiUtil.fila(clave, "Clave nueva:", txtNueva);
        UiUtil.fila(clave, "Confirmar clave nueva:", txtConfirmar);

        JPanel centro = new JPanel(new GridLayout(0, 1, 12, 12));
        centro.add(seccion("Datos personales", datos,
                UiUtil.boton("Guardar cambios", e -> guardarPerfil())));
        centro.add(seccion("Seguridad", clave,
                UiUtil.boton("Cambiar clave", e -> cambiarClave())));
        centro.add(seccion("Mantenimiento", new JLabel("Crea una copia de respaldo de los datos del sistema."),
                UiUtil.boton("Respaldar datos", e -> respaldar())));

        add(centro, BorderLayout.NORTH);
        refrescar();
    }

    private static JPanel seccion(String titulo, JComponent cuerpo, JButton accion) {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createTitledBorder(titulo));
        p.add(cuerpo, BorderLayout.CENTER);
        p.add(accion, BorderLayout.SOUTH);
        return p;
    }

    private void guardarPerfil() {
        try {
            app.cuentas().actualizarPerfil(persona, txtNombre.getText(), txtCorreo.getText());
            UiUtil.info(this, "Perfil actualizado.");
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void cambiarClave() {
        try {
            app.cuentas().cambiarClave(persona, new String(txtActual.getPassword()),
                    new String(txtNueva.getPassword()), new String(txtConfirmar.getPassword()));
            UiUtil.info(this, "Clave cambiada correctamente.");
            txtActual.setText("");
            txtNueva.setText("");
            txtConfirmar.setText("");
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void respaldar() {
        try {
            Path destino = Mantenimiento.respaldar(app.carpetaDatos());
            UiUtil.info(this, "Respaldo creado en:\n" + destino.toAbsolutePath());
        } catch (IOException ex) {
            UiUtil.error(this, "No se pudo crear el respaldo: " + ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        txtUsuario.setText(persona.getUsername());
        txtNombre.setText(persona.getNombre());
        txtCorreo.setText(persona.getCorreo());
        if (persona instanceof Estudiante est) {
            txtPrograma.setText(est.getPrograma());
            txtSemestre.setText(String.valueOf(est.getSemestre()));
        }
    }
}
