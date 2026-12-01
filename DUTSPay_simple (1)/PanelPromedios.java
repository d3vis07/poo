
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Promedios de DUTS por semana, mes, semestre o año. */
public class PanelPromedios extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Estudiante estudiante;
    private final JComboBox<Periodo> cmbPeriodo = new JComboBox<>(Periodo.values());
    private final JLabel lblCantidad = new JLabel();
    private final JLabel lblIngresos = new JLabel();
    private final JLabel lblGastos = new JLabel();
    private final JLabel lblNeto = new JLabel();
    private final DefaultTableModel modelo = UiUtil.modeloNoEditable("Periodo", "Flujo neto (DUTS)");

    public PanelPromedios(Aplicacion app, Estudiante est) {
        super(new BorderLayout(10, 10));
        this.app = app;
        this.estudiante = est;
        setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Calcular por:"));
        norte.add(cmbPeriodo);
        norte.add(UiUtil.boton("Exportar CSV", e -> UiUtil.exportarCsv(this, modelo, "promedios_duts.csv")));
        cmbPeriodo.addActionListener(e -> refrescar());

        JPanel estadisticas = new JPanel(new GridLayout(0, 1, 4, 4));
        estadisticas.add(lblCantidad);
        estadisticas.add(lblIngresos);
        estadisticas.add(lblGastos);
        estadisticas.add(lblNeto);

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(UiUtil.tabla(modelo)), BorderLayout.CENTER);
        add(estadisticas, BorderLayout.SOUTH);
        refrescar();
    }

    @Override
    public void refrescar() {
        Periodo periodo = (Periodo) cmbPeriodo.getSelectedItem();
        Estadisticas.Resumen r = app.finanzas().promedio(estudiante, periodo);
        lblCantidad.setText("Periodos con actividad (" + periodo + "): " + r.cantidadPeriodos());
        lblIngresos.setText("Promedio ingresado por " + periodo.toString().toLowerCase() + ": "
                + Dinero.formatear(r.promedioIngresos()));
        lblGastos.setText("Promedio gastado por " + periodo.toString().toLowerCase() + ": "
                + Dinero.formatear(r.promedioGastos()));
        lblNeto.setText("Promedio neto: " + Dinero.formatear(r.promedioNeto()));
        modelo.setRowCount(0);
        r.netoPorPeriodo().forEach((clave, neto) ->
                modelo.addRow(new Object[]{clave, Dinero.formatear(neto)}));
    }
}
