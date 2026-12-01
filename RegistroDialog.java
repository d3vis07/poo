
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Formulario de registro de un nuevo estudiante. */
public class RegistroDialog extends JDialog {

    private final Aplicacion app;
    private final JTextField txtUsuario = new JTextField(18);
    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtCorreo = new JTextField(18);
    private final JTextField txtPrograma = new JTextField(18);
    private final JSpinner spnSemestre = new JSpinner(new SpinnerNumberModel(1, 1, 12, 1));
    private final JPasswordField txtClave = new JPasswordField(18);
    private final JPasswordField txtConfirmar = new JPasswordField(18);

    public RegistroDialog(JFrame owner, Aplicacion app) {
        super(owner, "Registro de estudiante", true);
        this.app = app;

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        UiUtil.fila(form, "Usuario (3-20, letras/números):", txtUsuario);
        UiUtil.fila(form, "Nombre completo:", txtNombre);
        UiUtil.fila(form, "Correo institucional:", txtCorreo);
        UiUtil.fila(form, "Programa:", txtPrograma);
        UiUtil.fila(form, "Semestre:", spnSemestre);
        UiUtil.fila(form, "Clave (mín. 6):", txtClave);
        UiUtil.fila(form, "Confirmar clave:", txtConfirmar);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.add(UiUtil.boton("Registrar", e -> registrar()));
        botones.add(UiUtil.boton("Cancelar", e -> dispose()));

        JPanel raiz = new JPanel(new BorderLayout(10, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(owner);
    }

    private void registrar() {
        try {
            Estudiante e = app.cuentas().registrar(
                    txtUsuario.getText(), txtNombre.getText(), txtCorreo.getText(),
                    txtPrograma.getText(), (Integer) spnSemestre.getValue(),
                    new String(txtClave.getPassword()), new String(txtConfirmar.getPassword()));
            UiUtil.info(this, "Registro exitoso. Ingresa con el usuario '" + e.getUsername() + "'.");
            dispose();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}
