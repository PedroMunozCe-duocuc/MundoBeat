
package cl.mundobeat.persistence.repository;

import cl.mundobeat.model.Venta;
import cl.mundobeat.persistence.Dao.VentaDAO;
import cl.mundobeat.persistence.Dao.VentaDAOImpl;

import java.util.List;

public class VentaRepository {

    private final VentaDAO ventaDAO;

    public VentaRepository() {
        this.ventaDAO = new VentaDAOImpl();
    }

    public void guardar(Venta venta) {
        ventaDAO.guardar(venta);
    }

    public Venta buscarPorId(int idVenta) {
        return ventaDAO.buscarPorId(idVenta);
    }

    public List<Venta> listarTodos() {
        return ventaDAO.listarTodos();
    }
}
