
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * PERSISTENCIA: guarda la lista completa en un archivo binario (serialización Java)
 * cada vez que se crea, actualiza o elimina un elemento.
 */
public class RepositorioArchivo<T extends Identificable & Serializable> implements Repositorio<T> {

    private final Path archivo;
    private final List<T> elementos;

    public RepositorioArchivo(Path archivo) {
        this.archivo = archivo;
        this.elementos = cargar();
    }

    @Override
    public synchronized void crear(T entidad) {
        if (buscarPorId(entidad.getId()).isPresent()) {
            throw new IllegalStateException("Ya existe un registro con id " + entidad.getId());
        }
        elementos.add(entidad);
        guardar();
    }

    @Override
    public Optional<T> buscarPorId(String id) {
        return elementos.stream().filter(e -> e.getId().equals(id)).findFirst();
    }

    @Override
    public List<T> listar() {
        return new ArrayList<>(elementos);
    }

    @Override
    public synchronized void actualizar(T entidad) {
        for (int i = 0; i < elementos.size(); i++) {
            if (elementos.get(i).getId().equals(entidad.getId())) {
                elementos.set(i, entidad);
                guardar();
                return;
            }
        }
        throw new IllegalStateException("No existe el registro " + entidad.getId());
    }

    @Override
    public synchronized void eliminar(String id) {
        if (elementos.removeIf(e -> e.getId().equals(id))) {
            guardar();
        }
    }

    @SuppressWarnings("unchecked")
    private List<T> cargar() {
        if (!Files.exists(archivo)) {
            return new ArrayList<>();
        }
        try (ObjectInputStream in = new ObjectInputStream(
                new BufferedInputStream(Files.newInputStream(archivo)))) {
            return new ArrayList<>((List<T>) in.readObject());
        } catch (IOException | ClassNotFoundException ex) {
            throw new IllegalStateException("No se pudieron cargar los datos de " + archivo, ex);
        }
    }

    private void guardar() {
        try {
            if (archivo.getParent() != null) {
                Files.createDirectories(archivo.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(
                    new BufferedOutputStream(Files.newOutputStream(archivo)))) {
                out.writeObject(new ArrayList<>(elementos));
            }
        } catch (IOException ex) {
            throw new UncheckedIOException("No se pudieron guardar los datos en " + archivo, ex);
        }
    }
}
