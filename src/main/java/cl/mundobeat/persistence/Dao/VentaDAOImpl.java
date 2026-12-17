
package cl.mundobeat.persistence.Dao;

import cl.mundobeat.model.Venta;
import cl.mundobeat.model.DetalleVenta;
import cl.mundobeat.persistence.ConexionBD;

import java.sql.*;
import cl.mundobeat.model.Cliente;
import cl.mundobeat.model.Producto;
import cl.mundobeat.persistence.repository.ProductoRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VentaDAOImpl implements VentaDAO {

    @Override
    public void guardar(Venta venta) {

        String sqlVenta = """
                INSERT INTO venta (fecha, id_cliente, total)
                VALUES (?, ?, ?)
                """;

        String sqlDetalle = """
                INSERT INTO detalle_venta
                (id_venta, codigo_producto, cantidad, precio_unitario, subtotal)
                VALUES (?, ?, ?, ?, ?)
                """;

        Connection conexion = null;

        try {
            conexion = ConexionBD.conectar();
            conexion.setAutoCommit(false);

            // 1. Guardar la venta
            try (PreparedStatement psVenta = conexion.prepareStatement(
                    sqlVenta, Statement.RETURN_GENERATED_KEYS)) {

                psVenta.setDate(1, Date.valueOf(venta.getFecha()));
                psVenta.setInt(2, venta.getCliente().getIdCliente());
                psVenta.setDouble(3, venta.getTotal());

                psVenta.executeUpdate();

                // Recuperar el ID generado por MySQL
                try (ResultSet rs = psVenta.getGeneratedKeys()) {
                    if (rs.next()) {
                        venta.setIdVenta(rs.getInt(1));
                    } else {
                        throw new SQLException("No se pudo obtener el ID de la venta.");
                    }
                }
            }

            // 2. Guardar los detalles de la venta
            try (PreparedStatement psDetalle = conexion.prepareStatement(sqlDetalle)) {

                for (DetalleVenta detalle : venta.getDetalles()) {

                    psDetalle.setInt(1, venta.getIdVenta());
                    psDetalle.setString(2, detalle.getProducto().getCodigo());
                    psDetalle.setInt(3, detalle.getCantidad());
                    psDetalle.setDouble(4, detalle.getProducto().getPrecio());
                    psDetalle.setDouble(5, detalle.getSubtotal());

                    psDetalle.addBatch();
                }

                psDetalle.executeBatch();
            }

            // 3. Confirmar la transacción
            conexion.commit();

        } catch (SQLException e) {

            try {
                if (conexion != null) {
                    conexion.rollback();
                }
            } catch (SQLException ex) {
                e.addSuppressed(ex);
            }

            throw new RuntimeException("Error al guardar la venta.", e);

        } finally {

            try {
                if (conexion != null) {
                    conexion.setAutoCommit(true);
                    conexion.close();
                }
            } catch (SQLException e) {
                throw new RuntimeException("Error al cerrar la conexión.", e);
            }
        }
    }

    private Venta construirVenta(Connection conexion, ResultSet rs)
            throws SQLException {

        int idVenta = rs.getInt("id_venta");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();

        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre"),
                rs.getString("rut"),
                rs.getString("correo"),
                rs.getString("telefono")
        );

        Venta venta = new Venta(idVenta, fecha, cliente);

        String sqlDetalles = """
            SELECT codigo_producto, cantidad, precio_unitario
            FROM detalle_venta
            WHERE id_venta = ?
            """;

        ProductoRepository productoRepository = new ProductoRepository();

        try (PreparedStatement ps = conexion.prepareStatement(sqlDetalles)) {

            ps.setInt(1, idVenta);

            try (ResultSet rsDetalle = ps.executeQuery()) {

                while (rsDetalle.next()) {

                    String codigo = rsDetalle.getString("codigo_producto");
                    int cantidad = rsDetalle.getInt("cantidad");
                    double precio = rsDetalle.getDouble("precio_unitario");

                    Producto producto =
                            productoRepository.buscarPorCodigo(codigo);

                    if (producto == null) {
                        throw new SQLException(
                                "No se encontró el producto: " + codigo
                        );
                    }

                    DetalleVenta detalle =
                            new DetalleVenta(producto, cantidad, precio);

                    venta.agregarDetalle(detalle);
                }
            }
        }

        return venta;
    }
    @Override
    public Venta buscarPorId(int idVenta) {

        String sql = """
            SELECT v.id_venta, v.fecha,
                   c.id_cliente, c.nombre, c.rut,
                   c.correo, c.telefono
            FROM venta v
            JOIN cliente c ON v.id_cliente = c.id_cliente
            WHERE v.id_venta = ?
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idVenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return construirVenta(conexion, rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la venta.", e);
        }

        return null;
    }
    @Override
    public List<Venta> listarTodos() {

        List<Venta> ventas = new ArrayList<>();

        String sql = """
            SELECT v.id_venta, v.fecha,
                   c.id_cliente, c.nombre, c.rut,
                   c.correo, c.telefono
            FROM venta v
            JOIN cliente c ON v.id_cliente = c.id_cliente
            ORDER BY v.id_venta DESC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ventas.add(construirVenta(conexion, rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar las ventas.", e);
        }

        return ventas;
    }

}
