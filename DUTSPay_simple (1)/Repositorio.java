
import java.util.List;
import java.util.Optional;

/** Interfaz genérica CRUD para cualquier tipo de entidad. */
public interface Repositorio<T extends Identificable> {
    void crear(T entidad);
    Optional<T> buscarPorId(String id);
    List<T> listar();
    void actualizar(T entidad);
    void eliminar(String id);
}
