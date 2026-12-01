
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Component;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Ventana principal: menú lateral y área de contenido (CardLayout). */
public class MainFrame extends JFrame {

    private final CardLayout cards = new CardLayout();
    private final JPanel contenido = new JPanel(cards);
    private final Map<String, JPanel> paneles = new LinkedHashMap<>();

    public MainFrame(Aplicacion app, Persona persona) {
        super("DUTSPay - " + persona.getNombre());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 660);
        setLocationRelativeTo(null);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(UiUtil.PURPURA);
        menu.setBorder(new EmptyBorder(16, 12, 16, 12));

        JLabel marca = new JLabel("DUTSPay");
        marca.setFont(new Font("SansSerif", Font.BOLD, 20));
        marca.setForeground(Color.WHITE);
        marca.setAlignmentX(Component.LEFT_ALIGNMENT);
        menu.add(marca);
        menu.add(Box.createVerticalStrut(20));

        // POLIMORFISMO: las opciones del menú dependen del tipo de persona.
        for (String opcion : persona.getPermisos()) {
            JPanel panel = crearPanel(opcion, app, persona);
            paneles.put(opcion, panel);
            contenido.add(panel, opcion);
            menu.add(UiUtil.botonMenu(opcion, e -> mostrar(opcion)));
            menu.add(Box.createVerticalStrut(6));
        }
        menu.add(Box.createVerticalGlue());
        menu.add(UiUtil.botonMenu("Cerrar sesión", e -> cerrarSesion(app)));

        add(menu, BorderLayout.WEST);
        add(contenido, BorderLayout.CENTER);
        mostrar(persona.getPermisos().get(0));
    }

    private void mostrar(String opcion) {
        JPanel panel = paneles.get(opcion);
        if (panel instanceof Refrescable r) {
            r.refrescar();
        }
        cards.show(contenido, opcion);
    }

    private void cerrarSesion(Aplicacion app) {
        dispose();
        new LoginFrame(app).setVisible(true);
    }

    private static JPanel crearPanel(String opcion, Aplicacion app, Persona p) {
        return switch (opcion) {
            case "Inicio" -> new PanelInicio(app, p);
            case "Mis DUTS" -> new PanelDuts(app, (Estudiante) p);
            case "Enviar DUTS" -> new PanelEnviar(app, (Estudiante) p);
            case "Promedios" -> new PanelPromedios(app, (Estudiante) p);
            case "Eventos" -> new PanelEventos(app, (Estudiante) p);
            case "Gestionar eventos" -> new PanelAdminEventos(app);
            case "Perfil" -> new PanelPerfil(app, p);
            default -> throw new IllegalArgumentException("Opción desconocida: " + opcion);
        };
    }
}
