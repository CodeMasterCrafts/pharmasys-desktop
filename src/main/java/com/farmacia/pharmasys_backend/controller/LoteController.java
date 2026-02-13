package com.farmacia.pharmasys_backend.controller;

import com.farmacia.pharmasys_backend.model.Lote;
import com.farmacia.pharmasys_backend.model.Producto;
import com.farmacia.pharmasys_backend.repository.LoteRepository;
import com.farmacia.pharmasys_backend.repository.ProductoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class LoteController {

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @FXML private ComboBox<Producto> cbProductos;
    @FXML private TextField txtCantidad;
    @FXML private DatePicker dpVencimiento;
    @FXML private TextField txtCodigoLote;

    @FXML
    public void initialize() {
        // Cargar la lista de productos en el selector
        cbProductos.setItems(FXCollections.observableArrayList(productoRepository.findAll()));
        
        // Formato para mostrar solo el nombre del producto en el ComboBox
        cbProductos.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Producto item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getNombre());
            }
        });
        cbProductos.setButtonCell(cbProductos.getCellFactory().call(null));
    }

    @FXML
    public void guardarLote() {
        try {
            Lote nuevoLote = new Lote();
            nuevoLote.setProducto(cbProductos.getValue());
            nuevoLote.setCantidad(Integer.parseInt(txtCantidad.getText()));
            nuevoLote.setFechaVencimiento(dpVencimiento.getValue());
            nuevoLote.setCodigoLote(txtCodigoLote.getText());

            loteRepository.save(nuevoLote);
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION, "Lote registrado y stock actualizado.");
            alert.show();
            limpiar();
        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Error: " + e.getMessage()).show();
        }
    }

    private void limpiar() {
        txtCantidad.clear();
        txtCodigoLote.clear();
        dpVencimiento.setValue(null);
    }
}