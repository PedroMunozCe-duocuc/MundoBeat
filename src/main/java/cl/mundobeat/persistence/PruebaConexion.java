package cl.mundobeat.persistence;

import cl.mundobeat.model.Producto;
import cl.mundobeat.persistence.repository.ProductoRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Comprobacion de solo lectura de la conexion con MySQL.
 * No inserta, actualiza ni elimina datos: solo conecta y lista productos.
 */
public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            System.out.println("Conexion establecida con MySQL.");
            System.out.println("Base de datos: " + conexion.getCatalog());

            List<Producto> productos = new ProductoRepository().listarTodos();

            System.out.println("Productos registrados: " + productos.size());

            for (Producto producto : productos) {
                System.out.printf(" - %s | %s | stock: %d | precio final: %.0f%n",
                        producto.getCodigo(),
                        producto.getNombre(),
                        producto.getStock(),
                        producto.calcularPrecioFinal());
            }

        } catch (SQLException e) {
            System.err.println("No se pudo conectar a la base de datos: " + e.getMessage());
        } catch (RuntimeException e) {
            System.err.println("Error al consultar los productos: " + e.getMessage());
        }
    }
}
