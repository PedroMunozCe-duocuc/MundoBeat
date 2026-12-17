package cl.mundobeat.persistence.Dao;

import cl.mundobeat.model.*;

import java.util.ArrayList;
import java.util.List;
import cl.mundobeat.persistence.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class ProductoDAOImpl implements ProductoDAO {

    @Override
    public void guardar(Producto producto) {
        String sql = """
        
                INSERT INTO producto (codigo, nombre, precio, stock)
        VALUES (?, ?, ?, ?)
        """;

        try (Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {

                    sentencia.setString(1, producto.getCodigo());
                    sentencia.setString(2, producto.getNombre());
                    sentencia.setDouble(3, producto.getPrecio());
                    sentencia.setInt(4, producto.getStock());

                    sentencia.executeUpdate();
                }

                if (producto instanceof Instrumento instrumento) {

                    String consulta =
                            """
                    INSERT INTO
                            instrumento
                    (codigo,
                            marca, modelo,
                            tipo_instrumento)
                    VALUES (?, ?, ?, ?)
                    """;

                    try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                        sentencia.setString(1, instrumento.getCodigo());
                        sentencia.setString(2, instrumento.getMarca());
                        sentencia.setString(3, instrumento.getModelo());
                        sentencia.setString(4, instrumento.getTipoInstrumento());
                        sentencia.executeUpdate();
                    }

                } else if (producto instanceof
                            Amplificador amplificador) {

                    String consulta =
                            """
                    INSERT INTO
                            amplificador
                    (codigo, potencia, tipo_amplificacion)
                    VALUES (?, ?, ?)
                    """;

                    try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                        sentencia.setString(1, amplificador.getCodigo());
                        sentencia.setInt(2, amplificador.getPotencia());
                        sentencia.setString(3, amplificador.getTipoAmplificacion());
                        sentencia.executeUpdate();
                    }

                } else if
                            (producto instanceof Accesorio accesorio) {
                            String consulta = """
                    INSERT INTO accesorio
                    (codigo, categoria, material)
                    VALUES (?, ?, ?)
                    """;

                    try (PreparedStatement sentencia = conexion.prepareStatement(consulta)) {
                        sentencia.setString(1, accesorio.getCodigo());
                        sentencia.setString(2, accesorio.getCategoria());
                        sentencia.setString(3, accesorio.getMaterial());
                        sentencia.executeUpdate();
                    }
                }
                else {
                    throw new SQLException("Tipo de producto no reconocido.");
                }

                conexion.
            commit();

            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }

        } catch (

        SQLException e) {
        throw new RuntimeException("Error al guardar el producto", e);
        }
    }

    @Override
                public Producto buscarPorCodigo(String
                codigo) {

            String sql = """
        SELECT p.*, i.marca, i.
                modelo, i.tipo_instrumento,
               a.
                potencia, a.tipo_amplificacion,
               ac.
                categoria, ac.
               

            FROM producto p
        LEFT JOIN instrumento i ON p.codigo = i
             .codigo
        LEFT JOIN amplificador a ON p.codigo = a.codigo
        LEFT JOIN accesorio ac ON p.codigo = ac.

            codigo
        WHERE p.codigo = ?
        """;

            try (Connection conexion = ConexionBD.conectar(

                    );
                 PreparedStatement
                    sentencia = conexion.prepareStatement(sql)) {

                sentencia.setString(1, codigo);

                try (

                    ResultSet resultado = sentencia.executeQuery()) {

                    if (resultado.next()) {

                        String nombre = resultado.getString("nombre");
                        double precio = resultado.getDouble("precio");
                        int stock = resultado.getInt("stock");

                        if (resultado.getString("marca") != null) {
                    return new Instrumento(
                                    codigo, nombre, precio, stock,
                                    resultado.getString("marca"),
                                    resultado.getString("modelo"),
                                    resultado.getString("tipo_instrumento")
                            );
                        }

                        if (resultado.

                    getObject("potencia") != null) {
                            return new
                        Amplificador(
                                    codigo, nombre, precio, stock,
                                    resultado.getInt("potencia"),
                                    resultado.getString("tipo_amplificacion")
                            );
                        }

                        if (

        resultado.getString("categoria")
            != null) {
                            return new Accesorio
        (
                                    codigo, nombre, precio, stock,
                                    resultado.getString("categoria"),
                resultado.getString("material")
                            );
                        }
                    }
                }

            } catch (SQLException e) {
                throw new RuntimeException("Error al buscar el producto.", e);
            }

            return null;
        }



    @Override
    public List<Producto> listarTodos() {
                List<Producto> productos

        = new ArrayList<>();

            String sql =
             """
        SELECT p.*, i.marca, i.modelo, i.tipo_i
                      a.potencia, a.tipo_amplificacion,
               ac.

            categoria, ac.material
        FROM

                producto p
        LEFT JOIN instrumento i ON
                p.codigo = i.codigo
        LEFT JOIN
                amplificador a ON p.codigo = a.codigo
        LEFT JOIN
                accesorio ac ON p.

                     """;

            try (Connection conexion = ConexionBD.conectar();
                 PreparedStatement

                    sentencia = conexion.prepareStatement(sql);
                 ResultSet resultado = sentencia.executeQuery(
                            )) {

                while (
                            resultado.next()) {

                    String codigo = resultado.getString("codigo");
                    String

                nombre = resultado.getString("nombre");

                    double precio = resultado.getDouble("precio");
                    int stock = resultado.getInt("stock");

                    Producto producto = null;

                    if (
                            resultado.getString("marca") != null) {

                        producto = new Instrumento(
                                codigo, nombre,

                    precio, stock,
                                resultado.getString("marca"),
                                resultado.getString("modelo"),
                                resultado.getString("tipo_instrumento")
                        );

                    }

                else if (resultado.getObject(
                    "potencia") != null) {

        producto = new Amplificador(
                                codigo, nombre, precio, stock,
                                resultado.
        getInt("potencia"),
                                resultado.getString("tipo_amplificacion")
                        );

                    } else if (resultado.
                getString("categoria") != null) {

                        producto
                = new Accesorio(
                                codigo, nombre, precio, stock,
                                resultado.getString("categoria"),
                                resultado.getString("material")
                        );
                    }

                    if (producto != null) {
                        productos.add(producto);
                    }
                }

            } catch (SQLException e) {
                throw new RuntimeException("Error al listar los productos.", e);
            }
            return productos;
        }

    @Override
    public void actualizar(Producto producto) {

        String sqlProducto = """
      
                                     SET nombre = ?, precio = ?, stock
                            = ?
            WHERE codigo = ?
            """
                            ;

        try (
                            Connection conexion = ConexionBD.conectar()) {

            conexion.setAutoCommit(false);

            try {
                try (PreparedStatement sentencia =
                             conexion.prepareStatement(sqlProducto)) {

                    sentencia.setString(1, producto.getNombre());
                    sentencia.setDouble(2, producto.getPrecio());
                    sentencia.setInt(3, producto.getStock());
                    sentencia.setString(4, producto.getCodigo());

                    sentencia.executeUpdate();
                }

                if (producto instanceof Instrumento instrumento) {

                    String sql = """
                        UPDATE instrumento
                        SET marca = ?, modelo = ?, tipo_ins
                                        WHERE c
                                     """;

                    try (PreparedStatement
                            sentencia = conexion.
                            prepareStatement(sql)) {
                        sentencia.setString(1, instrumento.getMarca());
                        sentencia.setString(2, instrumento.getModelo());
                        sentencia.setString(3, instrumento.getTipoInstrumento());
                        sentencia.setString(4, producto.getCodigo());

                        int filasActualizadas = sentencia.executeUpdate();

                        if (filasActualizadas != 1) {
                            throw new SQLException(
                            "No se encontró el producto que se desea actualizar.");
                        }
                    }

                }
                            else if (producto instanceof Amplificador amplificador) {

                    String sql = """
                        UPDATE amplificador
                        SET potencia = ?, tipo_amplificacion = ?
                        WHERE codigo = ?
                        """;

                    try (PreparedStatement sentencia = conexion.prepareStatement(sql)) { sentencia.setInt(1, amplificador.getPotencia());
                        sentencia.setString(2, amplificador.getTipoAmplificacion());
                        sentencia.setString(3, amplificador.getCodigo());
                        sentencia.executeUpdate();
                    }

                } else if (producto instanceof Accesorio accesorio) {

                    String sql = """
            


        UPDATE accesorio
                        SET categoria = ?, material = ?
                        WHERE codigo = ?
                        """;

                    try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                        sentencia.setString(1, accesorio.getCategoria());
                        sentencia.setString(2, accesorio.getMaterial());
                        sentencia.setString(3, accesorio.getCodigo());
                        sentencia.executeUpdate();
                    }
                }
                else {
                    throw new SQLException("Tipo de producto no reconocido.");
                }
                conexion.commit();

            } catch (SQLException e) {

                conexion.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el producto.", e);
        }
    }



    @Override
    public void eliminar(String codigo) {
        String sql = "DELETE FROM producto WHERE codigo = ?";

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, codigo);

            sentencia.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al eliminar el producto.", e);
        }
        }
    }










