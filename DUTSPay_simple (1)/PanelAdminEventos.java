
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** CRUD de eventos para el administrador. */
public class PanelAdminEventos extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final DefaultTableModel modelo = UiUtil.modeloNoEditable(
            "Nombre", "Tipo", "Fecha", "Lugar", "Cupo", "Inscritos", "Recompensa");
    private final JTable tabla = UiUtil.tabla(modelo);
    private final List<Evento> filas = new ArrayList<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"General", "Con DUTS"});
    private final JTextField txtNombre = new JTextField(18);
    private final JTextField txtLugar = new JTextField(18);
    private final JTextField txtFecha = new JTextField(18);
    private final JTextField txtCupo = new JTextField(18);
    private final JTextField txtDuts = new JTextField(18);

    public PanelAdminEventos(Aplicacion app) {
        super(new BorderLayout(10, 10));
        this.app = app;
        setBorder(new EmptyBorder(12, 12, 12, 12));

        tabla.getSelectionModel().addListSelectionListener(ev -> {
            if (!ev.getValueIsAdjusting()) {
                cargarFormulario();
            }
        });

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        UiUtil.fila(form, "Tipo:", cmbTipo);
        UiUtil.fila(form, "Nombre:", txtNombre);
        UiUtil.fila(form, "Lugar:", txtLugar);
        UiUtil.fila(form, "Fecha (aaaa-mm-dd):", txtFecha);
        UiUtil.fila(form, "Cupo:", txtCupo);
        UiUtil.fila(form, "Recompensa DUTS (solo Con DUTS):", txtDuts);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botones.add(UiUtil.boton("Crear", e -> crear()));
        botones.add(UiUtil.boton("Actualizar seleccionado", e -> actualizar()));
        botones.add(UiUtil.boton("Eliminar seleccionado", e -> eliminar()));
        botones.add(UiUtil.boton("Limpiar", e -> limpiar()));

        JPanel sur = new JPanel(new BorderLayout(6, 6));
        sur.add(form, BorderLayout.CENTER);
        sur.add(botones, BorderLayout.SOUTH);

        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private Evento seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(fila);
    }

    private void cargarFormulario() {
        Evento ev = seleccionado();
        if (ev == null) {
            return;
        }
        cmbTipo.setSelectedItem(ev.getTipo());
        cmbTipo.setEnabled(false);
        txtNombre.setText(ev.getNombre());
        txtLugar.setText(ev.getLugar());
        txtFecha.setText(ev.getFecha().toString());
        txtCupo.setText(String.valueOf(ev.getCupo()));
        txtDuts.setText(ev instanceof EventoConDuts ecd ? String.valueOf(ecd.getRecompensa()) : "");
    }

    private void crear() {
        try {
            app.eventos().crear((String) cmbTipo.getSelectedItem(), txtNombre.getText(), txtLugar.getText(),
                    txtFecha.getText(), txtCupo.getText(), txtDuts.getText());
            UiUtil.info(this, "Evento creado.");
            limpiar();
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void actualizar() {
        Evento ev = seleccionado();
        if (ev == null) {
            UiUtil.error(this, "Selecciona un evento en la tabla.");
            return;
        }
        try {
            app.eventos().actualizar(ev.getId(), txtNombre.getText(), txtLugar.getText(),
                    txtFecha.getText(), txtCupo.getText(), txtDuts.getText());
            UiUtil.info(this, "Evento actualizado.");
            limpiar();
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void eliminar() {
        Evento ev = seleccionado();
        if (ev == null) {
            UiUtil.error(this, "Selecciona un evento en la tabla.");
            return;
        }
        if (!UiUtil.confirmar(this, "¿Eliminar el evento '" + ev.getNombre() + "'?")) {
            return;
        }
        app.eventos().eliminar(ev.getId());
        limpiar();
        refrescar();
    }

    private void limpiar() {
        tabla.clearSelection();
        cmbTipo.setEnabled(true);
        cmbTipo.setSelectedIndex(0);
        txtNombre.setText("");
        txtLugar.setText("");
        txtFecha.setText("");
        txtCupo.setText("");
        txtDuts.setText("");
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        filas.clear();
        for (Evento ev : app.eventos().listar()) {
            filas.add(ev);
            modelo.addRow(new Object[]{ev.getNombre(), ev.getTipo(), ev.getFecha().toString(), ev.getLugar(),
                ev.getCupo(), ev.getInscritos().size(), Dinero.formatear(ev.getRecompensa())});
        }
    }
}
