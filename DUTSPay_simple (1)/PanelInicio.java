
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Pantalla de inicio: saldo actual de DUTS y últimos movimientos. */
public class PanelInicio extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Persona persona;
    private final JLabel lblSaldo = new JLabel();
    private final JLabel lblEventos = new JLabel();
    private final DefaultTableModel modelo = UiUtil.modeloNoEditable("Fecha", "Tipo", "Efecto", "Descripción");

    public PanelInicio(Aplicacion app, Persona persona) {
        super(new BorderLayout(12, 12));
        this.app = app;
        this.persona = persona;
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel bienvenida = new JLabel("Hola, " + persona.getNombre());
        bienvenida.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 26));
        lblSaldo.setForeground(UiUtil.PURPURA);

        JPanel cabecera = new JPanel(new GridLayout(0, 1, 4, 4));
        cabecera.add(bienvenida);
        cabecera.add(new JLabel("Tipo de cuenta: " + persona.getTipo()));
        cabecera.add(new JLabel("Usuario: " + persona.getUsername()));

        if (persona instanceof Estudiante est) {
            cabecera.add(lblSaldo);
            cabecera.add(new JLabel("Programa: " + est.getPrograma() + " - Semestre " + est.getSemestre()));
            cabecera.add(new JLabel("Últimos movimientos:"));
            add(new JScrollPane(UiUtil.tabla(modelo)), BorderLayout.CENTER);
        } else if (persona instanceof Administrador adm) {
            cabecera.add(new JLabel("Área: " + adm.getArea()));
            cabecera.add(lblEventos);
        }
        add(cabecera, BorderLayout.NORTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        if (persona instanceof Estudiante est) {
            lblSaldo.setText("Saldo actual: " + Dinero.formatear(est.getSaldo()));
            modelo.setRowCount(0);
            app.finanzas().movimientos(est).stream().limit(5).forEach(t ->
                    modelo.addRow(new Object[]{UiUtil.fecha(t.getFecha()), t.getTipo(),
                        Dinero.formatear(t.getEfecto()), t.getDescripcion()}));
        } else {
            lblEventos.setText("Eventos registrados en el sistema: " + app.eventos().listar().size());
        }
    }
}
