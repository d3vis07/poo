
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/** Eventos UTS: ver, buscar, filtrar, inscribirse y darse de baja. */
public class PanelEventos extends JPanel implements Refrescable {

    private final Aplicacion app;
    private final Estudiante estudiante;
    private final JTextField txtBuscar = new JTextField(18);
    private final JComboBox<String> cmbFiltro = new JComboBox<>(
            new String[]{"Todos", "Generales", "Con recompensa DUTS"});
    private final DefaultTableModel modelo = UiUtil.modeloNoEditable("Nombre", "Tipo", "Fecha", "Lugar",
            "Cupos libres", "Recompensa", "Inscrito");
    private final JTable tabla = UiUtil.tabla(modelo);
    private final List<Evento> filas = new ArrayList<>();

    public PanelEventos(Aplicacion app, Estudiante est) {
        super(new BorderLayout(10, 10));
        this.app = app;
        this.estudiante = est;
        setBorder(new EmptyBorder(12, 12, 12, 12));

        txtBuscar.addActionListener(e -> refrescar());
        cmbFiltro.addActionListener(e -> refrescar());

        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT));
        norte.add(new JLabel("Buscar:"));
        norte.add(txtBuscar);
        norte.add(new JLabel("Mostrar:"));
        norte.add(cmbFiltro);
        norte.add(UiUtil.boton("Buscar", e -> refrescar()));

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.LEFT));
        sur.add(UiUtil.boton("Inscribirme", e -> inscribirse()));
        sur.add(UiUtil.boton("Darme de baja", e -> darseDeBaja()));

        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(sur, BorderLayout.SOUTH);
        refrescar();
    }

    private Evento seleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? null : filas.get(fila);
    }

    private void inscribirse() {
        Evento ev = seleccionado();
        if (ev == null) {
            UiUtil.error(this, "Selecciona un evento en la tabla.");
            return;
        }
        try {
            app.eventos().inscribirse(estudiante, ev);
            String mensaje = ev.getRecompensa() > 0
                    ? "Inscripción confirmada. Recibiste " + Dinero.formatear(ev.getRecompensa()) + "."
                    : "Inscripción confirmada.";
            UiUtil.info(this, mensaje);
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    private void darseDeBaja() {
        Evento ev = seleccionado();
        if (ev == null) {
            UiUtil.error(this, "Selecciona un evento en la tabla.");
            return;
        }
        if (!UiUtil.confirmar(this, "¿Darte de baja de '" + ev.getNombre() + "'?")) {
            return;
        }
        try {
            app.eventos().darseDeBaja(estudiante, ev);
            UiUtil.info(this, "Baja registrada.");
            refrescar();
        } catch (ReglaNegocioException ex) {
            UiUtil.error(this, ex.getMessage());
        }
    }

    @Override
    public void refrescar() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        String filtro = (String) cmbFiltro.getSelectedItem();
        modelo.setRowCount(0);
        filas.clear();
        for (Evento ev : app.eventos().listar()) {
            boolean coincideTexto = ev.getNombre().toLowerCase().contains(texto)
                    || ev.getLugar().toLowerCase().contains(texto);
            boolean coincideFiltro = switch (filtro) {
                case "Generales" -> ev.getRecompensa() == 0;
                case "Con recompensa DUTS" -> ev.getRecompensa() > 0;
                default -> true;
            };
            if (!coincideTexto || !coincideFiltro) {
                continue;
            }
            filas.add(ev);
            modelo.addRow(new Object[]{ev.getNombre(), ev.getTipo(), ev.getFecha().toString(), ev.getLugar(),
                ev.cuposDisponibles(),
                ev.getRecompensa() > 0 ? Dinero.formatear(ev.getRecompensa()) : "-",
                ev.estaInscrito(estudiante.getUsername()) ? "Sí" : "No"});
        }
    }
}
