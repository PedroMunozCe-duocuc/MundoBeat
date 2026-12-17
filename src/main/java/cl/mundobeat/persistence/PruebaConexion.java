
package cl.mundobeat.persistence;

import cl.mundobeat.model.Instrumento;
import cl.mundobeat.model.Producto;
import cl.mundobeat.persistence.Dao.ProductoDAOImpl;

import java.util.List;

public class PruebaConexion {

    public static void main(String[] args) {


        ProductoDAOImpl productoDAO = new ProductoDAOImpl();

        productoDAO.eliminar("INS099");

        System.out.println("Prueba de eliminación finalizada.");
    }
}
