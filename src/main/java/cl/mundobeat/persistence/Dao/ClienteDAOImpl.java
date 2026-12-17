package cl.mundobeat.persistence.Dao;
import cl.mundobeat.model.Cliente;
import cl.mundobeat.persistence.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
public class ClienteDAOImpl implements ClienteDAO{

    @Override
    public void guardar(Cliente cliente) {
        String sql = "INSERT INTO cliente (nombre, rut, correo, telefono) VALUES (?, ?, ?, ?)";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getRut());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    cliente.setIdCliente(rs.getInt(1));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar el cliente", e);
        }
    }

    @Override
    public Cliente buscarPorRut(String rut) {
        String sql = "SELECT * FROM cliente WHERE rut = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(
                            rs.getInt("id_cliente"),
                            rs.getString("nombre"),
                            rs.getString("rut"),
                            rs.getString("correo"),
                            rs.getString("telefono")
                    );
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el cliente", e);
        }

        return null;
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = "SELECT * FROM cliente";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("nombre"),
                        rs.getString("rut"),
                        rs.getString("correo"),
                        rs.getString("telefono")
                );

                clientes.add(cliente);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar los clientes", e);
        }

        return clientes;
    }

    @Override
    public void actualizar(Cliente cliente) {
        String sql = "UPDATE cliente SET nombre = ?, rut = ?, correo = ?, telefono = ? WHERE id_cliente = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getRut());
            ps.setString(3, cliente.getCorreo());
            ps.setString(4, cliente.getTelefono());
            ps.setInt(5, cliente.getIdCliente());

            int filasActualizadas = ps.executeUpdate();

            if (filasActualizadas != 1) {
                throw new SQLException("No se encontró el cliente que se desea actualizar.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el cliente", e);
        }
    }
}
