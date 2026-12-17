
package cl.mundobeat.persistence.repository;

import cl.mundobeat.model.Mantencion;
import cl.mundobeat.persistence.Dao.MantencionDAO;
import cl.mundobeat.persistence.Dao.MantencionDAOImpl;

import java.util.List;

public class MantencionRepository {

    private final MantencionDAO mantencionDAO;

    public MantencionRepository() {
        this.mantencionDAO = new MantencionDAOImpl();
    }

    public void guardar(Mantencion mantencion) {
        mantencionDAO.guardar(mantencion);
    }

    public Mantencion buscarPorId(int idMantencion) {
        return mantencionDAO.buscarPorId(idMantencion);
    }

    public List<Mantencion> listarTodos() {
        return mantencionDAO.listarTodos();
    }
}
