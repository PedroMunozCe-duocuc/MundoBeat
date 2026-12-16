
package cl.mundobeat.persistence;

import cl.mundobeat.model.Instrumento;
import cl.mundobeat.model.Producto;
import cl.mundobeat.persistence.Dao.ProductoDAOImpl;

public class PruebaConexion {

    public static void main(String[] args) {

        ProductoDAOImpl productoDAO = new ProductoDAOImpl();

        Producto producto = productoDAO.buscarPorCodigo("INS099");

        if (producto != null) {
            System.out.println("Producto encontrado:");
            System.out.println(producto.getNombre());
            System.out.println(producto.getPrecio());

            if (producto instanceof Instrumento instrumento) {
                System.out.println(instrumento.getMarca());
                System.out.println(instrumento.getModelo());
                System.out.println(instrumento.getTipoInstrumento());
            }
        } else {
            System.out.println("Producto no encontrado.");
        }
    }
}
