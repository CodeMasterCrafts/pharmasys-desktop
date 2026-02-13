module com.farmacia.pharmasys_backend {
    requires javafx.controls;
    requires javafx.fxml;
    requires spring.boot;
    requires spring.boot.autoconfigure;
    requires spring.context;
    requires spring.beans;
    requires spring.core;
    requires spring.data.jpa;
    requires spring.data.commons;
    requires spring.tx;
    requires spring.aop;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;
    requires java.sql;
    requires static lombok;

    // Abrir paquetes para reflexión (Spring y JavaFX necesitan esto)
    opens com.farmacia.pharmasys_backend to spring.core, spring.beans, javafx.fxml;
    opens com.farmacia.pharmasys_backend.controller to spring.core, spring.beans, javafx.fxml;
    opens com.farmacia.pharmasys_backend.model to org.hibernate.orm.core, spring.core, spring.beans;
    opens com.farmacia.pharmasys_backend.service to spring.core, spring.beans, spring.context;

    // EXPORTAR paquetes para que otros módulos (como Spring) puedan usarlos
    exports com.farmacia.pharmasys_backend;
    exports com.farmacia.pharmasys_backend.controller;
    exports com.farmacia.pharmasys_backend.model;
    exports com.farmacia.pharmasys_backend.service; // ESTA LÍNEA ES LA QUE SOLUCIONA TU ERROR
}