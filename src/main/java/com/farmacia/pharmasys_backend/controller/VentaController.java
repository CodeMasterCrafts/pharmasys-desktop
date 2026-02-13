package com.farmacia.pharmasys_backend.controller;

import com.farmacia.pharmasys_backend.model.*;
import com.farmacia.pharmasys_backend.repository.LoteRepository;
import com.farmacia.pharmasys_backend.repository.ProductoRepository;
import com.farmacia.pharmasys_backend.service.VentaService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

import java.io.PrintWriter;
import java.io.File;
import java.time.format.DateTimeFormatter;

@Component
public class VentaController {

    @Autowired private VentaService ventaService;
    @Autowired private ProductoRepository productoRepository;
    @Autowired private LoteRepository loteRepository;

    @FXML private ComboBox<Producto> cbProducto;
    @FXML private TextField txtCantidad;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtEfectivo;

    @FXML private TableView<DetalleVenta> tblCarrito;
    @FXML private TableColumn<DetalleVenta, String> colProducto;
    @FXML private TableColumn<DetalleVenta, Integer> colCantidad;
    @FXML private TableColumn<DetalleVenta, Double> colSubtotal;

    @FXML private Label lblTotal;
    @FXML private Label lblPrecioUnitario;
    @FXML private Label lblCambio;

    @FXML private TextField txtClienteNombre;
    @FXML private TextField txtClienteNit;

    private ObservableList<DetalleVenta> carrito = FXCollections.observableArrayList();
    private Double totalVenta = 0.0;

    @FXML
    public void initialize() {

        ObservableList<Producto> todosLosProductos =
                FXCollections.observableArrayList(productoRepository.findAll());

        FilteredList<Producto> listaFiltrada =
                new FilteredList<>(todosLosProductos, p -> true);

        cbProducto.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldValue, newValue) -> {
            listaFiltrada.setPredicate(producto -> {
                if (newValue == null || newValue.isEmpty()) return true;
                return producto.getNombre().toLowerCase()
                        .contains(newValue.toLowerCase());
            });
            if (!listaFiltrada.isEmpty()) {
                cbProducto.show();
            }
        });

        cbProducto.getSelectionModel().selectedItemProperty()
                .addListener((obs, oldVal, newVal) -> {
                    if (newVal != null) {
                        lblPrecioUnitario.setText(
                                String.format("%.2f Bs", newVal.getPrecioVenta()));
                    } else {
                        lblPrecioUnitario.setText("0.00 Bs");
                    }
                });

        colProducto.setCellValueFactory(cd ->
                new javafx.beans.property.SimpleStringProperty(
                        cd.getValue().getProducto().getNombre()));

        colCantidad.setCellValueFactory(
                new PropertyValueFactory<>("cantidad"));

        colSubtotal.setCellValueFactory(
                new PropertyValueFactory<>("precioUnitario"));

        tblCarrito.setItems(carrito);

        // 🔹 LISTENER PARA CALCULAR VUELTO EN TIEMPO REAL
        txtEfectivo.textProperty().addListener((obs, oldVal, newVal) -> {
            calcularVuelto();
        });
    }

    @FXML
    public void agregarAlCarrito() {

        Producto productoSeleccionado = cbProducto.getValue();

        if (productoSeleccionado == null) {
            mostrarAlerta("Atención", "Por favor, seleccione un producto.");
            return;
        }

        try {

            String textoCantidad = txtCantidad.getText();

            if (textoCantidad == null || textoCantidad.isEmpty()) {
                mostrarAlerta("Error", "Debe ingresar una cantidad.");
                return;
            }

            int cantSolicitada = Integer.parseInt(textoCantidad);

            if (cantSolicitada <= 0) {
                mostrarAlerta("Error", "La cantidad debe ser mayor a cero.");
                return;
            }

            int stockDisponible =
                    loteRepository.findByProductoOrderByFechaVencimientoAsc(productoSeleccionado)
                            .stream()
                            .mapToInt(Lote::getCantidad)
                            .sum();

            if (cantSolicitada > stockDisponible) {
                mostrarAlerta("Sin Stock",
                        "Solo quedan " + stockDisponible + " unidades.");
                return;
            }

            DetalleVenta detalle = new DetalleVenta();
            detalle.setProducto(productoSeleccionado);
            detalle.setCantidad(cantSolicitada);
            detalle.setPrecioUnitario(
                    productoSeleccionado.getPrecioVenta() * cantSolicitada);

            carrito.add(detalle);
            actualizarTotal();

            txtCantidad.setText("1");
            txtBuscar.clear();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "La cantidad debe ser un número.");
        }
    }

    @FXML
    public void finalizarVenta() {

        try {

            double efectivo = txtEfectivo.getText().isEmpty()
                    ? 0
                    : Double.parseDouble(txtEfectivo.getText());

            if (efectivo < totalVenta) {
                mostrarAlerta("Pago insuficiente",
                        "El efectivo no cubre el total de la venta.");
                return;
            }

            Venta venta = new Venta();
            venta.setTotal(totalVenta);

            ventaService.realizarVenta(venta, new ArrayList<>(carrito));

            new Alert(Alert.AlertType.INFORMATION,
                    "Venta realizada con éxito").show();

            // 🔹 LIMPIAR TODO
            carrito.clear();
            totalVenta = 0.0;
            lblTotal.setText("Total: 0.00 Bs");
            lblCambio.setText("0.00 Bs");
            txtEfectivo.clear();

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Efectivo no válido.");
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR,
                    "Error: " + e.getMessage()).show();
        }
    }

    private void actualizarTotal() {
        totalVenta = carrito.stream()
                .mapToDouble(DetalleVenta::getPrecioUnitario)
                .sum();

        lblTotal.setText(String.format("Total: %.2f Bs", totalVenta));
        calcularVuelto();
    }

    private void calcularVuelto() {
        try {

            double efectivo = txtEfectivo.getText().isEmpty()
                    ? 0
                    : Double.parseDouble(txtEfectivo.getText());

            double cambio = efectivo - totalVenta;

            if (cambio >= 0) {
                lblCambio.setText(
                        String.format("%.2f Bs", cambio));
                lblCambio.setStyle(
                        "-fx-text-fill: #28a745; -fx-font-size: 18; -fx-font-weight: bold;");
            } else {
                lblCambio.setText("Falta dinero");
                lblCambio.setStyle(
                        "-fx-text-fill: #dc3545; -fx-font-size: 14;");
            }

        } catch (NumberFormatException e) {
            lblCambio.setText("Error");
        }
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    @FXML
public void imprimirRecibo() {
    if (carrito.isEmpty()) {
        mostrarAlerta("Error", "El carrito está vacío.");
        return;
    }

    String nombreCli = txtClienteNombre.getText().isEmpty() ? "SIN NOMBRE" : txtClienteNombre.getText().toUpperCase();
    String nitCli = txtClienteNit.getText().isEmpty() ? "0" : txtClienteNit.getText();

    try {
        File out = new File("recibo_venta.txt");
        try (PrintWriter writer = new PrintWriter(out)) {
            writer.println("=================================");
            writer.println("        PHARMASYS - FARMACIA     ");
            writer.println("=================================");
            writer.println("Fecha: " + java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            
            // DATOS DEL CLIENTE [NUEVO]
            writer.println("Cliente: " + nombreCli);
            writer.println("NIT/CI : " + nitCli);
            
            writer.println("---------------------------------");
            writer.println(String.format("%-20s %-5s %-8s", "Producto", "Cant", "Subtotal"));
            
            for (DetalleVenta d : carrito) {
                writer.println(String.format("%-20s %-5d %-8.2f Bs", 
                    d.getProducto().getNombre(), d.getCantidad(), d.getPrecioUnitario()));
            }
            
            writer.println("---------------------------------");
            writer.println(String.format("TOTAL A PAGAR: %.2f Bs", totalVenta));
            writer.println("Efectivo: " + txtEfectivo.getText() + " Bs");
            writer.println("Cambio: " + lblCambio.getText());
            writer.println("=================================");
            writer.println("     ¡GRACIAS POR SU COMPRA!     ");
        }
        mostrarAlerta("Impresión", "Recibo con datos de cliente generado.");
    } catch (Exception e) {
        mostrarAlerta("Error", "No se pudo generar el recibo.");
    }
}
}
