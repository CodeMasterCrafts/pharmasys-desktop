package com.farmacia.pharmasys_backend;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class StageInitializer 
        implements ApplicationListener<PharmasysBackendApplication.StageReadyEvent> {

    private final ApplicationContext applicationContext;

    public StageInitializer(ApplicationContext applicationContext) {
        this.applicationContext = applicationContext;
    }

    @Override
    public void onApplicationEvent(PharmasysBackendApplication.StageReadyEvent event) {
        try {

            FXMLLoader fxmlLoader =
                    new FXMLLoader(StageInitializer.class.getResource("/fxml/main.fxml"));

            fxmlLoader.setControllerFactory(applicationContext::getBean);

            Parent parent = fxmlLoader.load();

            Stage stage = event.getStage();
            stage.setScene(new Scene(parent, 800, 600));
            stage.setTitle("PharmaSys - Sistema de Farmacia");
            stage.show();

        } catch (IOException e) {
            throw new RuntimeException(
                    "Error al cargar la pantalla principal: " + e.getMessage(), e);
        }
    }
}
