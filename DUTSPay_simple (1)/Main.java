
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // Si falla, se usa el aspecto por defecto de Java.
            }
            Path carpeta = Paths.get("datos");
            Repositorio<Persona> personas = new RepositorioArchivo<>(carpeta.resolve("personas.dat"));
            Repositorio<Evento> eventos = new RepositorioArchivo<>(carpeta.resolve("eventos.dat"));

            ServicioFinanzas finanzas = new ServicioFinanzas(personas);
            Aplicacion app = new Aplicacion(
                    new ServicioCuentas(personas),
                    finanzas,
                    new ServicioEventos(eventos, finanzas),
                    carpeta);
            new LoginFrame(app).setVisible(true);
        });
    }
}
