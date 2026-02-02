package com.group32.sexual_health_app.models;

import com.group32.sexual_health_app.SexualHealthApp;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;

public class NavigationBar extends HBox {
    private Button home;
    private Button kBase;
    private Button notifs;
    private Button testHub;

    public NavigationBar() {
        home = new Button("Home");
        kBase = new Button("Knowledge base");
        notifs = new Button("Notifications");
        testHub = new Button("Testing hub");
        getChildren().addAll(home, kBase, notifs, testHub);

        home.setOnAction(e -> goToHome());
        kBase.setOnAction(e -> goToKBase());
        notifs.setOnAction(e -> goToNotifs());
        testHub.setOnAction(e -> goToTestHub());
    }

    private void goToHome() {}

    private void goToKBase() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ((Stage) kBase.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void goToNotifs() {}
    private void goToTestHub() {}
}
