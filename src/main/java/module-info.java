module com.group32.sexual_health_app {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;


    opens com.group32.sexual_health_app to javafx.fxml;
    exports com.group32.sexual_health_app;
}