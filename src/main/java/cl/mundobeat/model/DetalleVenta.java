package cl.mundobeat.model;



public class DetalleVenta {
    private Producto producto;
    private int cantidad;
    private double subtotal;
    private double precioUnitario;


    public DetalleVenta(Producto producto, int cantidad) {
        this(producto, cantidad, producto.calcularPrecioFinal());
    }

    public DetalleVenta(Producto producto, int cantidad, double precioUnitario) {
        setProducto(producto);
        setCantidad(cantidad);

        if (precioUnitario < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo.");
        }

        this.precioUnitario = precioUnitario;
        this.subtotal = precioUnitario * cantidad;
    }

    public void setProducto(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        this.producto = producto;
    }

    public void setCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
        }
        this.cantidad = cantidad;
    }
    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public double getPrecioUnitario() {
        return precioUnitario;
    }


}
