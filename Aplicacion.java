
import java.nio.file.Path;

/** Agrupa los servicios para pasarlos a la interfaz gráfica. */
public record Aplicacion(ServicioCuentas cuentas, ServicioFinanzas finanzas,
                         ServicioEventos eventos, Path carpetaDatos) {
}
