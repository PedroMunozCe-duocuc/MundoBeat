package cl.mundobeat.model;
import java.time.LocalDate;
import java.util.ArrayList;
import cl.mundobeat.model.Cliente;
import cl.mundobeat.model.DetalleVenta;

public class Venta {
    private int idVenta;
    private LocalDate fecha;
    private Cliente cliente;
    private ArrayList<DetalleVenta> detalles;
    private double total;

    public Venta(int idVenta, LocalDate fecha, Cliente cliente) {
        setIdVenta(idVenta);
        setFecha(fecha);
        setCliente(cliente);
        this.detalles = new ArrayList<>();
        this.total = 0;
    }

    public Venta(LocalDate fecha, Cliente cliente) {
        setFecha(fecha);
        setCliente(cliente);
        this.detalles = new ArrayList<>();
        this.total = 0;
    }

    public void setIdVenta(int idVenta) {
        if (idVenta <= 0) {
            throw new IllegalArgumentException("El ID de la venta debe ser mayor que cero.");
        }
        this.idVenta = idVenta;
    }

    public void setFecha(LocalDate fecha) {
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha no puede ser nula.");
        }
        this.fecha = fecha;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El cliente no puede ser nulo.");
        }
        this.cliente = cliente;
    }
    public void agregarDetalle(DetalleVenta detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo.");
        }

        detalles.add(detalle);
        total += detalle.getSubtotal();
    }

    public int getIdVenta() {
        return idVenta;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public double getTotal() {
        return total;
    }
    public LocalDate getFecha() {
        return fecha;
    }
    public ArrayList<DetalleVenta> getDetalles() {
        return new ArrayList<>(detalles);
    }
    public void eliminarDetalle(DetalleVenta detalle) {
        if (detalle == null) {
            throw new IllegalArgumentException("El detalle no puede ser nulo.");
        }

        if (detalles.remove(detalle)) {
            calcularTotal();
        }
    }

    private void calcularTotal() {
        total = 0;

        for (DetalleVenta detalle : detalles) {
            total += detalle.getSubtotal();
        }
    }
}
