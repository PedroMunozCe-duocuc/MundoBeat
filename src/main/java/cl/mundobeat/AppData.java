package cl.mundobeat;

import cl.mundobeat.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class AppData {
    public static final ObservableList<Producto> productos = FXCollections.observableArrayList();
    public static final ObservableList<Cliente> clientes = FXCollections.observableArrayList();
    public static final ObservableList<Venta> ventas = FXCollections.observableArrayList();
    public static final ObservableList<Mantencion> mantenciones = FXCollections.observableArrayList();

    private AppData() {}

    public static int siguienteClienteId() { return clientes.stream().mapToInt(Cliente::getIdCliente).max().orElse(0) + 1; }
    public static int siguienteVentaId() { return ventas.stream().mapToInt(Venta::getIdVenta).max().orElse(0) + 1; }
    public static int siguienteMantencionId() { return mantenciones.stream().mapToInt(Mantencion::getIdMantencion).max().orElse(0) + 1; }

    public static void cargarDatosDemo() {
        if (!productos.isEmpty()) return;
        productos.add(new Instrumento("INS001", "Guitarra Stratocaster", 300000, 5, "Fender", "Stratocaster", "Cuerda"));
        productos.add(new Amplificador("AMP001", "Amplificador Vox", 400000, 3, 100, "Valvular"));
        productos.add(new Accesorio("ACC001", "Cable de instrumento", 10000, 20, "Cables", "Plástico"));
    }
}
