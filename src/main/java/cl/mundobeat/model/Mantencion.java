package cl.mundobeat.model;
import java.time.LocalDate;
import cl.mundobeat.interfaces.Mantenible;


public class Mantencion {
    private int idMantencion;
    private LocalDate fecha;
    private Cliente cliente;
    private Mantenible producto;

    private double costo;
    private String descripcion;



    public Mantencion(int idMantencion, LocalDate fecha,
                      Cliente cliente, Mantenible producto) {

        this(fecha, cliente, producto);
        setIdMantencion(idMantencion);
    }

    public Mantencion(LocalDate fecha, Cliente cliente,
                      Mantenible producto) {

        setFecha(fecha);
        setCliente(cliente);
        setProducto(producto);

        this.costo = producto.calcularCostoMantencion();
        this.descripcion = producto.descripcionMantencion();
    }

    public void setIdMantencion(int idMantencion) {
        if (idMantencion <= 0) {
            throw new IllegalArgumentException(
                    "El ID de mantención debe ser mayor que cero.");
        }
        this.idMantencion = idMantencion;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException(
                    "La fecha no puede ser nula.");
        }
        this.fecha = fecha;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo.");
        }
        this.cliente = cliente;
    }

    public void setProducto(Mantenible producto) {
        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto debe ser válido para mantención.");
        }
        this.producto = producto;
    }

    public void setCosto(double costo) {
        if (costo < 0) {
            throw new IllegalArgumentException("El costo no puede ser negativo.");
        }
        this.costo = costo;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }


    public int getIdMantencion() {
        return idMantencion;
    }



    public Mantenible getProducto() {
        return producto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public LocalDate getFecha() {
        return fecha;
    }


    public double getCosto() {
        return costo;
    }

    public String getDescripcion() {
        return descripcion;
    }
}
