package com.group32.sexual_health_app;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.services.UserService;
import com.group32.sexual_health_app.utils.UserSession;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

public class SexualHealthApp extends Application {
    @Override
    public void start(Stage stage) throws IOException, ExecutionException, InterruptedException {
        FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 335, 720);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}