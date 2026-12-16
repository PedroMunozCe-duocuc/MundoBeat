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

        // Instrumentos
        productos.add(new Instrumento("INS001", "Guitarra Stratocaster", 300000, 5, "Fender", "Stratocaster", "Cuerda"));
        productos.add(new Instrumento("INS002", "Guitarra Les Paul Standard", 1250000, 2, "Gibson", "Les Paul Standard", "Eléctrica"));
        productos.add(new Instrumento("INS003", "Teclado PSR-E373", 320000, 4, "Yamaha", "PSR-E373", "Teclado"));
        productos.add(new Instrumento("INS004", "Bajo Jazz Bass", 450000, 3, "Squier", "Jazz Bass", "Bajo eléctrico"));

        // Amplificadores
        productos.add(new Amplificador("AMP001", "Amplificador Vox", 400000, 3, 100, "Valvular"));
        productos.add(new Amplificador("AMP002", "Amplificador DSL40CR", 850000, 2, 40, "Valvular"));
        productos.add(new Amplificador("AMP003", "Amplificador Champion 20", 180000, 4, 20, "Transistor"));
        productos.add(new Amplificador("AMP004", "Amplificador Crush 35RT", 390000, 3, 35, "Transistor"));

        // Accesorios
        productos.add(new Accesorio("ACC001", "Cable de instrumento", 10000, 20, "Cables", "Plástico"));
        productos.add(new Accesorio("ACC002", "Cuerdas EXL110", 8500, 40, "Cuerdas", "Níquel"));
        productos.add(new Accesorio("ACC003", "Funda de guitarra acolchada", 25000, 15, "Fundas", "Nylon"));
        productos.add(new Accesorio("ACC004", "Estuche rígido para bajo", 75000, 6, "Estuches", "Madera"));
        productos.add(new Accesorio("ACC005", "Soporte de guitarra", 32000, 10, "Soporte", "Acero"));
    }
}
