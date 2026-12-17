
package cl.mundobeat.persistence.Dao;

import cl.mundobeat.model.Venta;
import java.util.List;

public interface VentaDAO {

    void guardar(Venta venta);

    Venta buscarPorId(int idVenta);

    List<Venta> listarTodos();

}
