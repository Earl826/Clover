module com.group32.sexual_health_app {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.group32.sexual_health_app to javafx.fxml;
    exports com.group32.sexual_health_app;
}