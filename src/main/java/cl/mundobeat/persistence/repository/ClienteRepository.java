
package cl.mundobeat.persistence.repository;

import cl.mundobeat.model.Cliente;
import cl.mundobeat.persistence.Dao.ClienteDAO;
import cl.mundobeat.persistence.Dao.ClienteDAOImpl;

import java.util.List;

public class ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteRepository() {
        this.clienteDAO = new ClienteDAOImpl();
    }

    public void guardar(Cliente cliente) {
        clienteDAO.guardar(cliente);
    }

    public Cliente buscarPorRut(String rut) {
        return clienteDAO.buscarPorRut(rut);
    }

    public List<Cliente> listarTodos() {
        return clienteDAO.listarTodos();
    }

    public void actualizar(Cliente cliente) {
        clienteDAO.actualizar(cliente);
    }
}
