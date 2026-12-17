
package cl.mundobeat;

import cl.mundobeat.model.*;
import cl.mundobeat.persistence.repository.*;

import java.time.LocalDate;
import java.util.List;

public class PruebaVentaDAO {

    public static void main(String[] args) {

        ClienteRepository clienteRepo = new ClienteRepository();
        ProductoRepository productoRepo = new ProductoRepository();
        VentaRepository ventaRepo = new VentaRepository();

        // Obtener clientes y productos existentes
        List<Cliente> clientes = clienteRepo.listarTodos();
        List<Producto> productos = productoRepo.listarTodos();

        if (clientes.isEmpty() || productos.isEmpty()) {
            System.out.println("Se necesitan clientes y productos registrados.");
            return;
        }

        // Seleccionar un cliente y dos productos
        Cliente cliente = clientes.get(0);
        Producto producto1 = productos.get(0);

        // Crear una venta nueva
        Venta venta = new Venta(LocalDate.now(), cliente);

        venta.agregarDetalle(new DetalleVenta(producto1, 1));

        // Guardar la venta
        ventaRepo.guardar(venta);

        System.out.println("Venta registrada correctamente.");
        System.out.println("ID generado: " + venta.getIdVenta());
        System.out.println("Total: " + venta.getTotal());

        // Recuperar la venta desde MySQL
        Venta ventaRecuperada =
                ventaRepo.buscarPorId(venta.getIdVenta());

        System.out.println("\nVenta recuperada:");
        System.out.println("Cliente: " +
                ventaRecuperada.getCliente().getNombre());
        System.out.println("Cantidad de detalles: " +
                ventaRecuperada.getDetalles().size());
        System.out.println("Total recuperado: " +
                ventaRecuperada.getTotal());
    }
}
