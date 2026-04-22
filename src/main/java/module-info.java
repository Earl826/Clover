module com.group32.sexual_health_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;
    requires java.logging;
    requires java.desktop;
    requires jdk.incubator.vector;
    requires com.google.zxing;
    requires org.controlsfx.controls;
    requires webcam.capture;
    requires com.google.zxing.javase;
    requires javafx.swing;


    opens com.group32.sexual_health_app to javafx.fxml;
    exports com.group32.sexual_health_app;
    exports com.group32.sexual_health_app.controllers;
    exports com.group32.sexual_health_app.utils;
    opens com.group32.sexual_health_app.controllers to javafx.fxml;
    exports com.group32.sexual_health_app.services;
    opens com.group32.sexual_health_app.services to javafx.fxml;
    exports com.group32.sexual_health_app.models;
    opens com.group32.sexual_health_app.models to com.google.gson;
    opens com.group32.sexual_health_app.utils to com.google.gson;
    exports components;
    opens components to javafx.fxml;
}