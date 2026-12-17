
package cl.mundobeat.persistence.Dao;

import cl.mundobeat.model.Mantencion;
import cl.mundobeat.persistence.ConexionBD;
import cl.mundobeat.model.Cliente;
import cl.mundobeat.model.Producto;
import cl.mundobeat.interfaces.Mantenible;
import cl.mundobeat.persistence.repository.ClienteRepository;
import cl.mundobeat.persistence.repository.ProductoRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import java.sql.*;

public class MantencionDAOImpl implements MantencionDAO {

    @Override
    public void guardar(Mantencion mantencion) {

        String sql = """
                INSERT INTO mantencion
                (fecha, id_cliente, codigo_producto, costo, descripcion)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setDate(1, Date.valueOf(mantencion.getFecha()));
            ps.setInt(2, mantencion.getCliente().getIdCliente());

            // Recuperar el código del producto mantenible
            String codigo = ((cl.mundobeat.model.Producto)
                    mantencion.getProducto()).getCodigo();

            ps.setString(3, codigo);
            ps.setDouble(4, mantencion.getCosto());
            ps.setString(5, mantencion.getDescripcion());

            ps.executeUpdate();

            // Recuperar el ID generado por MySQL
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    mantencion.setIdMantencion(rs.getInt(1));
                } else {
                    throw new SQLException(
                            "No se pudo obtener el ID de la mantención."
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar la mantención.", e
            );
        }
    }

    private Mantencion construirMantencion(ResultSet rs) throws SQLException {

        int idMantencion = rs.getInt("id_mantencion");
        LocalDate fecha = rs.getDate("fecha").toLocalDate();

        Cliente cliente = new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("nombre"),
                rs.getString("rut"),
                rs.getString("correo"),
                rs.getString("telefono")
        );

        String codigoProducto = rs.getString("codigo_producto");

        ProductoRepository productoRepository = new ProductoRepository();

        Producto producto = productoRepository.buscarPorCodigo(codigoProducto);

        if (!(producto instanceof Mantenible mantenible)) {
            throw new SQLException(
                    "El producto no existe o no admite mantenciones: "
                            + codigoProducto
            );
        }

        Mantencion mantencion = new Mantencion(
                idMantencion,
                fecha,
                cliente,
                mantenible
        );

// Recuperar los valores históricos desde MySQL
        mantencion.setCosto(rs.getDouble("costo"));
        mantencion.setDescripcion(rs.getString("descripcion"));

        return mantencion;
    }

    @Override
    public Mantencion buscarPorId(int idMantencion) {

        String sql = """
            SELECT m.id_mantencion, m.fecha,
                   m.id_cliente, c.nombre, c.rut,
                   c.correo, c.telefono,
                   m.codigo_producto,
                   m.costo,
                   m.descripcion
            FROM mantencion m
            JOIN cliente c ON m.id_cliente = c.id_cliente
            WHERE m.id_mantencion = ?
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, idMantencion);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return construirMantencion(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al buscar la mantención.", e
            );
        }

        return null;
    }

    @Override
    public List<Mantencion> listarTodos() {

        List<Mantencion> mantenciones = new ArrayList<>();

        String sql = """
            SELECT m.id_mantencion, m.fecha,
                   m.id_cliente, c.nombre, c.rut,
                   c.correo, c.telefono,
                   m.codigo_producto,
                   m.costo,
                   m.descripcion
            FROM mantencion m
            JOIN cliente c ON m.id_cliente = c.id_cliente
            ORDER BY m.id_mantencion DESC
            """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mantenciones.add(construirMantencion(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al listar las mantenciones.", e
            );
        }

        return mantenciones;
    }

}
