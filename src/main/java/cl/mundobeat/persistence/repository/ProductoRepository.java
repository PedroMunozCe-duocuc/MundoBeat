package cl.mundobeat.persistence.repository;
import cl.mundobeat.model.Producto;
import cl.mundobeat.persistence.Dao.ProductoDAO;
import cl.mundobeat.persistence.Dao.ProductoDAOImpl;

import java.util.List;

public class ProductoRepository {
    private final ProductoDAO productoDAO;

    public ProductoRepository() {
        this.productoDAO = new ProductoDAOImpl();
    }

    public void guardar(Producto producto) {
        productoDAO.guardar(producto);
    }

    public Producto buscarPorCodigo(String codigo) {
        return productoDAO.buscarPorCodigo(codigo);
    }

    public List<Producto> listarTodos() {
        return productoDAO.listarTodos();
    }

    public void actualizar(Producto producto) {
        productoDAO.actualizar(producto);
    }

    public void eliminar(String codigo) {
        productoDAO.eliminar(codigo);
    }
}
