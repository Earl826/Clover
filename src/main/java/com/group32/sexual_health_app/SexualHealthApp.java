package com.group32.sexual_health_app;

import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.TestKitService;
import com.group32.sexual_health_app.services.UserService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import jdk.incubator.vector.VectorOperators;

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

        UserService service = UserService.getInstance();
        AuthService authService = AuthService.getInstance();

        //authService.login("1@2.3", "password");
        //service.updateUserAddress("123 address lane");


    }

    public static void main(String[] args) {
        launch();
    }
}