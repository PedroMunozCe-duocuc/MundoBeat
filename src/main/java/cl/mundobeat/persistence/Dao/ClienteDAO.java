package cl.mundobeat.persistence.Dao;
import cl.mundobeat.model.Cliente;
import java.util.List;

public interface ClienteDAO {
    void guardar(Cliente cliente);

    Cliente buscarPorRut(String rut);

    List<Cliente> listarTodos();

    void actualizar(Cliente cliente);
}
