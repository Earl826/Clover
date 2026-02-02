module com.group32.sexual_health_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;


    opens com.group32.sexual_health_app to javafx.fxml;
    exports com.group32.sexual_health_app;
    exports com.group32.sexual_health_app.controllers;
    opens com.group32.sexual_health_app.controllers to javafx.fxml;
    exports com.group32.sexual_health_app.services;
    opens com.group32.sexual_health_app.services to javafx.fxml;
    exports com.group32.sexual_health_app.custom_views;
    opens com.group32.sexual_health_app.custom_views to javafx.fxml;
}