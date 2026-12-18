package cl.mundobeat.controller;

import cl.mundobeat.interfaces.Mantenible;
import cl.mundobeat.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javafx.collections.transformation.FilteredList;
import cl.mundobeat.persistence.repository.ProductoRepository;
import cl.mundobeat.persistence.repository.ClienteRepository;
import cl.mundobeat.persistence.repository.VentaRepository;
import cl.mundobeat.persistence.repository.MantencionRepository;

public class VentasController {
    @FXML private TextField nombreClienteField, rutClienteField, correoClienteField, telefonoClienteField;
    @FXML private ComboBox<Producto> productoCombo;
    @FXML private TextField cantidadField;
    @FXML private TableView<DetalleVenta> detallesTabla;
    @FXML private TableColumn<DetalleVenta, String> detalleProductoCol, detalleCantidadCol, detalleSubtotalCol;
    @FXML private Label totalLabel, ventaEstadoLabel;

    @FXML private TextField mantNombreField, mantRutField, mantCorreoField, mantTelefonoField;
    @FXML private ComboBox<Producto> productoMantCombo;
    @FXML private Label costoMantLabel, descripcionMantLabel, mantEstadoLabel;

    @FXML private TableView<Venta> tablaVentas;
    @FXML private TableColumn<Venta, String> colIdVenta, colFechaVenta, colClienteVenta, colTotalVenta;
    @FXML private TableView<DetalleVenta> tablaDetalleVenta;
    @FXML private TableColumn<DetalleVenta, String> colProductoDetalle, colCantidadDetalle, colSubtotalDetalle;
    @FXML private TableView<Mantencion> tablaMantenciones;
    @FXML private TableColumn<Mantencion, String> colIdMantencion, colFechaMantencion, colClienteMantencion,
            colDescripcionMantencion, colCostoMantencion;

    private final ObservableList<DetalleVenta> detallesActuales = FXCollections.observableArrayList();
    private final ProductoRepository productoRepository = new ProductoRepository();
    private final ClienteRepository clienteRepository = new ClienteRepository();
    private final VentaRepository ventaRepository = new VentaRepository();
    private final ObservableList<Venta> ventas = FXCollections.observableArrayList();
    private final MantencionRepository mantencionRepository = new MantencionRepository();
    private final ObservableList<Mantencion> mantenciones = FXCollections.observableArrayList();
    private final ObservableList<Producto> productos =
            FXCollections.observableArrayList();
    private boolean avisoConexionMostrado;

    @FXML
    private void initialize() {
        avisoConexionMostrado = false;
        try {
            productos.setAll(productoRepository.listarTodos());
        } catch (RuntimeException ex) {
            avisoConexion(ex);
        }
        productoCombo.setItems(productos);
        productoCombo.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getNombre() + " (" + p.getCodigo() + ") - " + moneda(p.calcularPrecioFinal()));
            }
        });
        productoCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? "Selecciona un producto" : p.getNombre() + " (" + p.getCodigo() + ")");
            }
        });

        detalleProductoCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        detalleCantidadCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));
        detalleSubtotalCol.setCellValueFactory(c -> new SimpleStringProperty(moneda(c.getValue().getSubtotal())));
        detallesTabla.setItems(detallesActuales);

        FilteredList<Producto> productosMantenibles =
                new FilteredList<>(productos,
                        p -> p instanceof Mantenible);

        productoMantCombo.setItems(productosMantenibles);

        productoMantCombo.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? null : p.getNombre() + " (" + p.getCodigo() + ")");
            }
        });
        productoMantCombo.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Producto p, boolean empty) {
                super.updateItem(p, empty);
                setText(empty || p == null ? "Selecciona instrumento o amplificador" : p.getNombre());
            }
        });
        productoMantCombo.setOnAction(e -> mostrarInfoMantencion());
        configurarHistoriales();
        actualizarTotal();
    }

    /** Conecta las pestañas de historial con los datos obtenidos desde la base de datos. */
    private void configurarHistoriales() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Historial de ventas
        colIdVenta.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdVenta())));
        colFechaVenta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(formatoFecha)));
        colClienteVenta.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colTotalVenta.setCellValueFactory(c -> new SimpleStringProperty(moneda(c.getValue().getTotal())));
        try {
            ventas.setAll(ventaRepository.listarTodos());
        } catch (RuntimeException ex) {
            avisoConexion(ex);
        }
        tablaVentas.setItems(ventas);

        // Detalle de la venta seleccionada
        colProductoDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProducto().getNombre()));
        colCantidadDetalle.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getCantidad())));
        colSubtotalDetalle.setCellValueFactory(c -> new SimpleStringProperty(moneda(c.getValue().getSubtotal())));
        tablaDetalleVenta.setItems(FXCollections.observableArrayList());

        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada == null) {
                tablaDetalleVenta.setItems(FXCollections.observableArrayList());
            } else {
                tablaDetalleVenta.setItems(FXCollections.observableArrayList(seleccionada.getDetalles()));
            }
        });

        // Historial de mantenciones
        colIdMantencion.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdMantencion())));
        colFechaMantencion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFecha().format(formatoFecha)));
        colClienteMantencion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombre()));
        colDescripcionMantencion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colCostoMantencion.setCellValueFactory(c -> new SimpleStringProperty(moneda(c.getValue().getCosto())));
        try {
            mantenciones.setAll(mantencionRepository.listarTodos());
        } catch (RuntimeException ex) {
            avisoConexion(ex);
        }
        tablaMantenciones.setItems(mantenciones);    }

    @FXML private void agregarDetalle() {
        try {
            Producto p = productoCombo.getValue();
            if (p == null) throw new IllegalArgumentException("Selecciona un producto.");
            int cantidad = Integer.parseInt(cantidadField.getText().trim());
            if (cantidad <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor que cero.");
            int reservado = detallesActuales.stream().filter(d -> d.getProducto() == p).mapToInt(DetalleVenta::getCantidad).sum();
            if (cantidad + reservado > p.getStock()) throw new IllegalArgumentException("Stock insuficiente. Disponible: " + (p.getStock() - reservado));
            detallesActuales.add(new DetalleVenta(p, cantidad));
            cantidadField.clear();
            actualizarTotal();
        } catch (NumberFormatException e) { aviso("Cantidad inválida", "Ingresa una cantidad entera."); }
          catch (IllegalArgumentException e) { aviso("No se pudo agregar", e.getMessage()); }
    }

    @FXML private void quitarDetalle() {
        DetalleVenta d = detallesTabla.getSelectionModel().getSelectedItem();
        if (d == null) { aviso("Selecciona un detalle", "Selecciona una fila para quitarla."); return; }
        detallesActuales.remove(d);
        actualizarTotal();
    }


    @FXML
    private void registrarVenta() {
        try {

            if (detallesActuales.isEmpty()) {
                throw new IllegalArgumentException(
                        "Agrega al menos un producto a la venta."
                );
            }

            // 1. Validar el stock antes de registrar la venta
            for (DetalleVenta d : detallesActuales) {

                if (d.getCantidad() > d.getProducto().getStock()) {
                    throw new IllegalArgumentException(
                            "Stock insuficiente para " +
                                    d.getProducto().getNombre()
                    );
                }
            }
            ventas.setAll(ventaRepository.listarTodos());

            // 2. Obtener o registrar al cliente
            Cliente cliente = obtenerCliente(
                    nombreClienteField,
                    rutClienteField,
                    correoClienteField,
                    telefonoClienteField
            );

            // 3. Crear una venta nueva
            Venta venta = new Venta(LocalDate.now(), cliente);

            for (DetalleVenta d : detallesActuales) {
                venta.agregarDetalle(d);
            }

            // 4. Guardar la venta y sus detalles en MySQL
            ventaRepository.guardar(venta);

            // 5. Actualizar los productos desde MySQL
            productos.setAll(productoRepository.listarTodos());

            // 6. Mostrar confirmación
            ventaEstadoLabel.setText(
                    "Venta N° " + venta.getIdVenta() +
                            " registrada. Total: " + moneda(venta.getTotal())
            );

            // 7. Limpiar los datos del formulario
            detallesActuales.clear();
            actualizarTotal();
            limpiarClienteVenta();

        } catch (IllegalArgumentException e) {

            aviso("No se pudo registrar la venta", e.getMessage());

        } catch (RuntimeException e) {

            aviso("Error al registrar la venta", e.getMessage());
        }
    }



    @FXML
    private void registrarMantencion() {
        try {

            Producto p = productoMantCombo.getValue();

            if (!(p instanceof Mantenible mantenible)) {
                throw new IllegalArgumentException(
                        "Selecciona un instrumento o amplificador."
                );
            }

            // 1. Obtener o registrar al cliente
            Cliente cliente = obtenerCliente(
                    mantNombreField,
                    mantRutField,
                    mantCorreoField,
                    mantTelefonoField
            );

            // 2. Crear una mantención nueva
            Mantencion m = new Mantencion(
                    LocalDate.now(),
                    cliente,
                    mantenible
            );

            // 3. Guardar en MySQL
            mantencionRepository.guardar(m);

            // 4. Actualizar el historial
            mantenciones.setAll(mantencionRepository.listarTodos());

            // 5. Mostrar confirmación
            mantEstadoLabel.setText(
                    "Mantención N° " + m.getIdMantencion() +
                            " registrada. Costo: " + moneda(m.getCosto())
            );

            // 6. Limpiar formulario
            limpiarClienteMantencion();

        } catch (IllegalArgumentException e) {

            aviso("No se pudo registrar la mantención", e.getMessage());

        } catch (RuntimeException e) {

            aviso("Error al registrar la mantención", e.getMessage());
        }
    }


    private Cliente obtenerCliente(TextField nombre, TextField rut,
                                   TextField correo, TextField telefono) {

        String rutIngresado = rut.getText().trim();

        // Buscar si el cliente ya existe en la base de datos
        Cliente cliente = clienteRepository.buscarPorRut(rutIngresado);

        if (cliente != null) {

            // Actualizar sus datos
            cliente.setNombre(nombre.getText().trim());
            cliente.setCorreo(correo.getText().trim());
            cliente.setTelefono(telefono.getText().trim());

            clienteRepository.actualizar(cliente);

            return cliente;
        }

        // Si no existe, crear y guardar un cliente nuevo
        Cliente nuevoCliente = new Cliente(
                nombre.getText().trim(),
                rutIngresado,
                correo.getText().trim(),
                telefono.getText().trim()
        );

        clienteRepository.guardar(nuevoCliente);

        return nuevoCliente;
    }
    private void mostrarInfoMantencion() {
        Producto p = productoMantCombo.getValue();
        if (p instanceof Mantenible m) {
            costoMantLabel.setText(moneda(m.calcularCostoMantencion()));
            descripcionMantLabel.setText(m.descripcionMantencion());
        } else {
            costoMantLabel.setText("-");
            descripcionMantLabel.setText("Selecciona un producto mantenible.");
        }
    }
    private void actualizarTotal() {
        double total = detallesActuales.stream().mapToDouble(DetalleVenta::getSubtotal).sum();
        totalLabel.setText("Total: " + moneda(total));
    }
    private void limpiarClienteVenta() { nombreClienteField.clear(); rutClienteField.clear(); correoClienteField.clear(); telefonoClienteField.clear(); }
    private void limpiarClienteMantencion() { mantNombreField.clear(); mantRutField.clear(); mantCorreoField.clear(); mantTelefonoField.clear(); }
    @FXML private void cerrarVentana() { ((Stage) totalLabel.getScene().getWindow()).close(); }
    private String moneda(double v) { return "$" + String.format("%,.0f", v); }
    private void aviso(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        a.setTitle("MundoBeat"); a.setHeaderText(titulo); a.showAndWait();
    }
    private void avisoConexion(RuntimeException ex) {
        if (avisoConexionMostrado) return;
        avisoConexionMostrado = true;
        Alert a = new Alert(Alert.AlertType.ERROR,
                "No se pudo conectar con la base de datos.\n" +
                "Verifica que el servidor MySQL esté encendido y vuelve a abrir la ventana.\n\n" +
                "Detalle: " + ex.getMessage(),
                ButtonType.OK);
        a.setTitle("MundoBeat"); a.setHeaderText("Sin conexión a la base de datos"); a.showAndWait();
    }
}
