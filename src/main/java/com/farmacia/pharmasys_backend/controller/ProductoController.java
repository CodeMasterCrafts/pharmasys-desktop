package com.farmacia.pharmasys_backend.controller;

import com.farmacia.pharmasys_backend.model.Producto;
import com.farmacia.pharmasys_backend.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProductoController {

    @Autowired
    private ProductoRepository productoRepository;

    // Campos para el formulario
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;

    // Componentes para la tabla
    @FXML private TableView<Producto> tblProductos;
    @FXML private TableColumn<Producto, Long> colId;
    @FXML private TableColumn<Producto, String> colNombre;
    @FXML private TableColumn<Producto, Double> colPrecio;

    private ObservableList<Producto> listaProductos = FXCollections.observableArrayList();

    /**
     * Este método se ejecuta automáticamente cuando JavaFX carga el FXML.
     */
    @FXML
public void initialize() {

    colId.setCellValueFactory(new PropertyValueFactory<>("id"));
    colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
    colPrecio.setCellValueFactory(new PropertyValueFactory<>("precioVenta"));

    // 🔹 FORMATEAR PRECIO EN Bs
    colPrecio.setCellFactory(tc -> new TableCell<Producto, Double>() {
        @Override
        protected void updateItem(Double price, boolean empty) {
            super.updateItem(price, empty);

            if (empty || price == null) {
                setText(null);
            } else {
                setText(String.format("%.2f Bs", price));
            }
        }
    });

    listarProductos();
}


    @FXML
    public void guardarProducto() {
        try {
            if (txtNombre.getText().isEmpty() || txtPrecio.getText().isEmpty()) {
                throw new RuntimeException("Por favor llena todos los campos.");
            }

            Producto p = new Producto();
            p.setNombre(txtNombre.getText());
            p.setPrecioVenta(Double.parseDouble(txtPrecio.getText()));
            
            productoRepository.save(p); // Persistencia en SQLite
            
            limpiarCampos();
            listarProductos(); // Refrescar la tabla
            
            mostrarAlerta("Éxito", "Producto registrado correctamente.");
        } catch (Exception e) {
            mostrarAlerta("Error", "No se pudo guardar: " + e.getMessage());
        }
    }

    private void listarProductos() {
        List<Producto> productos = productoRepository.findAll();
        listaProductos.setAll(productos);
        tblProductos.setItems(listaProductos);
    }

    private void limpiarCampos() {
        txtNombre.clear();
        txtPrecio.clear();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}