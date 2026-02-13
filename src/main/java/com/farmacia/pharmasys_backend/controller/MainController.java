package com.farmacia.pharmasys_backend.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class MainController {

    @FXML private StackPane contentArea;
    private final ApplicationContext context;

    public MainController(ApplicationContext context) {
        this.context = context;
    }

    @FXML
    public void mostrarProductos() {
        cargarVista("/fxml/productos_view.fxml"); // Cambiaremos el nombre del viejo main a este
    }

    @FXML
    public void mostrarLotes() {
        cargarVista("/fxml/lotes.fxml");
    }

    @FXML
    public void mostrarVentas() {
        cargarVista("/fxml/ventas_view.fxml");
    }

    private void cargarVista(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(context::getBean);
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}