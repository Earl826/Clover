package com.group32.sexual_health_app;

import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.UserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class SexualHealthApp extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 335, 720);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();


        AuthService.getInstance();
    }

    public static void main(String[] args) {
        launch();
    }
}