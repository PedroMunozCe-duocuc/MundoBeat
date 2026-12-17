package cl.mundobeat.persistence.Dao;
import cl.mundobeat.model.Producto;
import java.util.List;
public interface ProductoDAO {

    void guardar(Producto producto);

    Producto buscarPorCodigo(String codigo);

    List<Producto> listarTodos();

    void actualizar(Producto producto);

    void eliminar(String codigo);

}
