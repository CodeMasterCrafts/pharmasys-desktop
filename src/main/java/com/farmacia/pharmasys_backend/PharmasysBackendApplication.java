package com.farmacia.pharmasys_backend;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationEvent;


@SpringBootApplication
@EnableJpaRepositories("com.farmacia.pharmasys_backend.repository") // Fuerza el escaneo de repositorios
@EntityScan("com.farmacia.pharmasys_backend.model")
public class PharmasysBackendApplication extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        // Inicia Spring Boot en segundo plano
        this.context = new SpringApplicationBuilder()
                .sources(PharmasysBackendApplication.class)
                .run();
    }

    @Override
    public void start(Stage primaryStage) {
        // Avisa a Spring que la ventana está lista para mostrarse
        context.publishEvent(new StageReadyEvent(primaryStage));
    }

    @Override
    public void stop() {
        this.context.close();
        Platform.exit();
    }

    // Evento personalizado para coordinar Spring y JavaFX
    public static class StageReadyEvent extends ApplicationEvent {
        public StageReadyEvent(Stage stage) {
            super(stage);
        }
        public Stage getStage() {
            return ((Stage) getSource());
        }
    }

    public static void main(String[] args) {
        Application.launch(PharmasysBackendApplication.class, args);
    }
}