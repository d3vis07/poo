
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Tareas de mantenimiento: respaldo de los archivos de datos. */
public final class Mantenimiento {

    private Mantenimiento() {
    }

    /** Copia todos los archivos .dat a una carpeta datada dentro de /datos/respaldos. */
    public static Path respaldar(Path carpetaDatos) throws IOException {
        String marca = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        Path destino = carpetaDatos.resolve("respaldos").resolve(marca);
        Files.createDirectories(destino);
        try (DirectoryStream<Path> archivos = Files.newDirectoryStream(carpetaDatos, "*.dat")) {
            for (Path archivo : archivos) {
                Files.copy(archivo, destino.resolve(archivo.getFileName()));
            }
        }
        return destino;
    }
}
