package cl.mundobeat.controller;

import cl.mundobeat.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import cl.mundobeat.persistence.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class ProductosController {
    @FXML private ComboBox<String> tipoCombo;
    @FXML private TextField codigoField, nombreField, precioField, stockField;
    @FXML private TextField atributo1Field, atributo2Field, atributo3Field, buscarField;
    @FXML private Label atributo1Label, atributo2Label, atributo3Label, estadoLabel;
    @FXML private TableView<Producto> tablaProductos;
    @FXML private TableColumn<Producto, String> codigoCol, nombreCol, tipoCol, detalleCol;
    @FXML private TableColumn<Producto, String> precioCol, stockCol;

    private final ProductoRepository productoRepository = new ProductoRepository();

    private final ObservableList<Producto> productos =
            FXCollections.observableArrayList();
    private Producto seleccionado;
    private FilteredList<Producto> filtrados;

    @FXML
    private void initialize() {
        tipoCombo.getItems().setAll("Instrumento", "Amplificador", "Accesorio");
        tipoCombo.getSelectionModel().selectFirst();
        tipoCombo.setOnAction(e -> actualizarCampos());
        actualizarCampos();

        codigoCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        nombreCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        tipoCol.setCellValueFactory(c -> new SimpleStringProperty(tipo(c.getValue())));
        detalleCol.setCellValueFactory(c -> new SimpleStringProperty(detalle(c.getValue())));
        precioCol.setCellValueFactory(c -> new SimpleStringProperty(moneda(c.getValue().calcularPrecioFinal())));
        stockCol.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getStock())));

        try {
            productos.setAll(productoRepository.listarTodos());
        } catch (RuntimeException ex) {
            alertaConexion(ex);
        }
        filtrados = new FilteredList<>(productos, p -> true);

        tablaProductos.setItems(filtrados);
        tablaProductos.getSelectionModel().selectedItemProperty().addListener((obs, old, value) -> cargarSeleccion(value));
        buscarField.textProperty().addListener((obs, old, value) -> {
            String q = value == null ? "" : value.toLowerCase().trim();
            filtrados.setPredicate(p -> p.getCodigo().toLowerCase().contains(q) || p.getNombre().toLowerCase().contains(q));
        });
    }

    private void actualizarCampos() {
        String tipo = tipoCombo.getValue();
        if (tipo == null) return;
        if (tipo.equals("Instrumento")) {
            atributo1Label.setText("Marca"); atributo2Label.setText("Modelo"); atributo3Label.setText("Tipo instrumento");
        } else if (tipo.equals("Amplificador")) {
            atributo1Label.setText("Potencia (W)"); atributo2Label.setText("Tipo amplificación"); atributo3Label.setText("(No aplica)");
        } else {
            atributo1Label.setText("Categoría"); atributo2Label.setText("Material"); atributo3Label.setText("(No aplica)");
        }
        atributo3Field.setDisable(!tipo.equals("Instrumento"));
        if (!tipo.equals("Instrumento")) atributo3Field.clear();
    }

    @FXML private void guardarProducto() {
        try {
            String codigo = requerido(codigoField.getText(), "Código");
            String nombre = requerido(nombreField.getText(), "Nombre");
            double precio = Double.parseDouble(precioField.getText().trim());
            int stock = Integer.parseInt(stockField.getText().trim());
            String a1 = requerido(atributo1Field.getText(), atributo1Label.getText());
            String a2 = requerido(atributo2Field.getText(), atributo2Label.getText());
            Producto nuevo;
            switch (tipoCombo.getValue()) {
                case "Instrumento" -> nuevo = new Instrumento(codigo, nombre, precio, stock, a1, a2,
                        requerido(atributo3Field.getText(), "Tipo instrumento"));
                case "Amplificador" -> nuevo = new Amplificador(codigo, nombre, precio, stock,
                        Integer.parseInt(a1), a2);
                default -> nuevo = new Accesorio(codigo, nombre, precio, stock, a1, a2);
            }
            if (seleccionado == null) {

                boolean existe = productos.stream()
                        .anyMatch(p -> p.getCodigo().equalsIgnoreCase(codigo));

                if (existe) {
                    alerta("Código duplicado", "Ya existe un producto con ese código.");
                    return;
                }

                productoRepository.guardar(nuevo);
                productos.add(nuevo);

                estadoLabel.setText("Producto registrado correctamente.");

            } else {

                // Actualizar el producto existente sin reemplazar el objeto
                seleccionado.setNombre(nuevo.getNombre());
                seleccionado.setPrecio(nuevo.getPrecio());
                seleccionado.setStock(nuevo.getStock());

                if (seleccionado instanceof Instrumento actual
                        && nuevo instanceof Instrumento actualizado) {

                    actual.setMarca(actualizado.getMarca());
                    actual.setModelo(actualizado.getModelo());
                    actual.setTipoInstrumento(actualizado.getTipoInstrumento());

                } else if (seleccionado instanceof Amplificador actual
                        && nuevo instanceof Amplificador actualizado) {

                    actual.setPotencia(actualizado.getPotencia());
                    actual.setTipoAmplificacion(actualizado.getTipoAmplificacion());

                } else if (seleccionado instanceof Accesorio actual
                        && nuevo instanceof Accesorio actualizado) {

                    actual.setCategoria(actualizado.getCategoria());
                    actual.setMaterial(actualizado.getMaterial());
                }
                productoRepository.actualizar(seleccionado);
                estadoLabel.setText("Producto actualizado correctamente.");
            }
            limpiarFormulario();
        } catch (NumberFormatException ex) {
            alerta("Revisa los datos", "Precio, stock y potencia deben ser números válidos.");
        } catch (IllegalArgumentException ex) {
            alerta("No se pudo guardar", ex.getMessage());
        } catch (RuntimeException ex) {
            alerta("Error de base de datos", "No se pudo guardar el producto. Detalle: " + ex.getMessage());
        }
    }

    @FXML private void eliminarProducto() {
        Producto p = tablaProductos.getSelectionModel().getSelectedItem();
        if (p == null) { alerta("Selecciona un producto", "Debes seleccionar un producto de la tabla."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar " + p.getNombre() + "?", ButtonType.YES, ButtonType.NO);
        confirm.setHeaderText("Confirmar eliminación");
        if (confirm.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                productoRepository.eliminar(p.getCodigo());
            } catch (RuntimeException ex) {
                alerta("Error de base de datos", "No se pudo eliminar el producto. Detalle: " + ex.getMessage());
                return;
            }

            productos.remove(p);

            limpiarFormulario();
            estadoLabel.setText("Producto eliminado.");
        }
    }

    @FXML private void limpiarFormulario() {
        seleccionado = null;
        tablaProductos.getSelectionModel().clearSelection();
        codigoField.clear(); nombreField.clear(); precioField.clear(); stockField.clear();
        atributo1Field.clear(); atributo2Field.clear(); atributo3Field.clear();
        codigoField.setDisable(false);
        tipoCombo.setDisable(false);
    }

    @FXML private void abrirVentas() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/mundobeat/view/ventas-view.fxml"));
            Stage stage = new Stage();
            stage.setTitle("MundoBeat | Ventas y mantenciones");
            stage.setScene(new Scene(loader.load(), 1050, 680));
            stage.setMinWidth(900); stage.setMinHeight(600);
            stage.show();
        } catch (Exception e) { alerta("Error", "No fue posible abrir la ventana: " + e.getMessage()); }
    }

    private void cargarSeleccion(Producto p) {
        if (p == null) return;
        seleccionado = p;
        codigoField.setText(p.getCodigo()); nombreField.setText(p.getNombre());
        precioField.setText(String.valueOf(p.getPrecio())); stockField.setText(String.valueOf(p.getStock()));
        tipoCombo.setValue(tipo(p));
        if (p instanceof Instrumento i) {
            atributo1Field.setText(i.getMarca()); atributo2Field.setText(i.getModelo()); atributo3Field.setText(i.getTipoInstrumento());
        } else if (p instanceof Amplificador a) {
            atributo1Field.setText(String.valueOf(a.getPotencia())); atributo2Field.setText(a.getTipoAmplificacion()); atributo3Field.clear();
        } else if (p instanceof Accesorio a) {
            atributo1Field.setText(a.getCategoria()); atributo2Field.setText(a.getMaterial()); atributo3Field.clear();
        }
        codigoField.setDisable(true);
        tipoCombo.setDisable(true);
    }

    private String tipo(Producto p) {
        if (p instanceof Instrumento) return "Instrumento";
        if (p instanceof Amplificador) return "Amplificador";
        return "Accesorio";
    }
    private String detalle(Producto p) {
        if (p instanceof Instrumento i) return i.getMarca() + " / " + i.getModelo();
        if (p instanceof Amplificador a) return a.getPotencia() + " W / " + a.getTipoAmplificacion();
        if (p instanceof Accesorio a) return a.getCategoria() + " / " + a.getMaterial();
        return "";
    }
    private String requerido(String value, String campo) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        return value.trim();
    }
    private String moneda(double v) { return "$" + String.format("%,.0f", v); }
    private void alerta(String titulo, String mensaje) {
        Alert a = new Alert(Alert.AlertType.WARNING, mensaje, ButtonType.OK);
        a.setTitle("MundoBeat"); a.setHeaderText(titulo); a.showAndWait();
    }
    private void alertaConexion(RuntimeException ex) {
        Alert a = new Alert(Alert.AlertType.ERROR,
                "No se pudo conectar con la base de datos.\n" +
                "Verifica que el servidor MySQL esté encendido y vuelve a abrir la ventana.\n\n" +
                "Detalle: " + ex.getMessage(),
                ButtonType.OK);
        a.setTitle("MundoBeat"); a.setHeaderText("Sin conexión a la base de datos"); a.showAndWait();
    }
}
