
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/** Enviar DUTS a otro estudiante. */
public class PanelEnviar extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Estudiante estudiante;
    private final JLabel lblSaldo = new JLabel();
    private final JTextField txtDestino = new JTextField(18);
    private final JTextField txtMonto = new JTextField(10);
    private final JTextField txtDescripcion = new JTextField(18);

    public PanelEnviar(Aplicacion app, Estudiante est) {
        super(new BorderLayout(12, 12));
        this.app = app;
        this.estudiante = est;
        setBorder(new EmptyBorder(16, 16, 16, 16));

        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblSaldo.setForeground(UiUtil.PURPURA);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        UiUtil.fila(form, "Usuario del destinatario:", txtDestino);
        UiUtil.fila(form, "Monto (DUTS):", txtMonto);
        UiUtil.fila(form, "Descripción (opcional):", txtDescripcion);

        JPanel norte = new JPanel(new GridLayout(0, 1, 4, 4));
        norte.add(lblSaldo);
        norte.add(new JLabel("Límite por transferencia: " + Dinero.formatear(ServicioFinanzas.LIMITE_TRANSFERENCIA)));

        JPanel sur = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        sur.add(UiUtil.boton("Enviar DUTS", e -> enviar()));

        add(norte, BorderLayout.NORTH);
        add(form, BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private void enviar() {
        try {
            app.finanzas().transferir(estudiante, txtDestino.getText(),
                    Entrada.decimal(txtMonto.getText(), "monto"), txtDescripcion.getText());
            UiUtil.info(this, "Transferencia realizada con éxito.");
            txtDestino.setText("");
            txtMonto.setText("");
            txtDescripcion.setText("");
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        lblSaldo.setText("Saldo disponible: " + Dinero.formatear(estudiante.getSaldo()));
    }
}
