
package cl.mundobeat.persistence.Dao;

import cl.mundobeat.model.Mantencion;
import java.util.List;

public interface MantencionDAO {

    void guardar(Mantencion mantencion);

    Mantencion buscarPorId(int idMantencion);

    List<Mantencion> listarTodos();

}
