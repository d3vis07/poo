
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** CRUD del dinero digital DUTS: Crear (recargar), Leer (tabla), Actualizar y Eliminar movimientos. */
public class PanelDuts extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Estudiante estudiante;
    private final JLabel lblSaldo = new JLabel();
    private final DefaultTableModel modelo = UiUtil.modeloNoEditable(
            "ID", "Fecha", "Tipo", "Efecto", "Contraparte", "Descripción");
    private final JTable tabla = UiUtil.tabla(modelo);
    private final List<Transaccion> filas = new ArrayList<>();
    private final JTextField txtMonto = new JTextField(8);
    private final JTextField txtDescripcion = new JTextField(20);

    public PanelDuts(Aplicacion app, Estudiante est) {
        super(new BorderLayout(10, 10));
        this.app = app;
        this.estudiante = est;
        setBorder(new EmptyBorder(12, 12, 12, 12));

        lblSaldo.setFont(new Font("SansSerif", Font.BOLD, 20));
        lblSaldo.setForeground(UiUtil.PURPURA);
        add(lblSaldo, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Monto:"));
        form.add(txtMonto);
        form.add(new JLabel("Descripción:"));
        form.add(txtDescripcion);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(UiUtil.boton("Recargar (crear)", e -> recargar()));
        botones.add(UiUtil.boton("Retirar (crear)", e -> retirar()));
        botones.add(UiUtil.boton("Editar descripción", e -> editar()));
        botones.add(UiUtil.boton("Eliminar", e -> eliminar()));
        botones.add(UiUtil.boton("Exportar CSV", e -> UiUtil.exportarCsv(this, modelo, "movimientos_duts.csv")));

        JPanel sur = new JPanel(new GridLayout(0, 1));
        sur.add(form);
        sur.add(botones);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private void recargar() {
        try {
            app.finanzas().recargar(estudiante, Dinero.redondear(
                    Entrada.decimal(txtMonto.getText(), "monto")), txtDescripcion.getText());
            limpiarFormulario();
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void retirar() {
        try {
            app.finanzas().retirar(estudiante,
                    Entrada.decimal(txtMonto.getText(), "monto"), txtDescripcion.getText());
            limpiarFormulario();
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void editar() {
        Transaccion sel = seleccionada();
        if (sel == null) {
            UiUtil.error(this, "Selecciona un movimiento en la tabla.");
            return;
        }
        String nueva = JOptionPane.showInputDialog(this, "Nueva descripción:", sel.getDescripcion());
        if (nueva == null) {
            return;
        }
        try {
            app.finanzas().actualizarDescripcion(estudiante, sel.getId(), nueva);
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        Transaccion sel = seleccionada();
        if (sel == null) {
            UiUtil.error(this, "Selecciona un movimiento en la tabla.");
            return;
        }
        if (!UiUtil.confirmar(this, "¿Eliminar el movimiento '" + sel.getTipo() + "'?")) {
            return;
        }
        try {
            app.finanzas().eliminarMovimiento(estudiante, sel.getId());
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private Transaccion seleccionada() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(fila);
    }

    private void limpiarFormulario() {
        txtMonto.setText("");
        txtDescripcion.setText("");
    }

    @Override
    public void refrescar() {
        lblSaldo.setText("Saldo actual: " + Dinero.formatear(estudiante.getSaldo()));
        modelo.setRowCount(0);
        filas.clear();
        for (Transaccion t : app.finanzas().movimientos(estudiante)) {
            filas.add(t);
            modelo.addRow(new Object[]{t.getId(), UiUtil.fecha(t.getFecha()), t.getTipo(),
                Dinero.formatear(t.getEfecto()), t.getContraparte(), t.getDescripcion()});
        }
    }
}
