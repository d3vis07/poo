
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** Pantalla de ingreso al sistema. */
public class LoginFrame extends JFrame {

    private final Aplicacion app;
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtClave = new JPasswordField();

    public LoginFrame(Aplicacion app) {
        super("DUTSPay - Ingreso");
        this.app = app;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("DUTSPay", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titulo.setForeground(UiUtil.PURPURA);
        JLabel subtitulo = new JLabel("Plataforma financiera digital UTS", SwingConstants.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 6));
        form.add(new JLabel("Usuario:"));
        form.add(txtUsuario);
        form.add(new JLabel("Clave:"));
        form.add(txtClave);

        JButton btnIngresar = UiUtil.boton("Ingresar", e -> ingresar());
        JButton btnRegistro = UiUtil.boton("Registrarme", e -> new RegistroDialog(this, app).setVisible(true));
        getRootPane().setDefaultButton(btnIngresar);

        JPanel botones = new JPanel(new GridLayout(1, 2, 8, 8));
        botones.add(btnIngresar);
        botones.add(btnRegistro);

        JPanel encabezado = new JPanel(new GridLayout(2, 1));
        encabezado.add(titulo);
        encabezado.add(subtitulo);

        JPanel raiz = new JPanel(new BorderLayout(12, 12));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        raiz.add(encabezado, BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(botones, BorderLayout.SOUTH);
        setContentPane(raiz);
        pack();
        setLocationRelativeTo(null);
    }

    private void ingresar() {
        try {
            Persona p = app.cuentas().login(txtUsuario.getText(), new String(txtClave.getPassword()));
            new MainFrame(app, p).setVisible(true);
            dispose();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }
}
