package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class TestkitCreatorController {

    @FXML private TextField nameField;

    @FXML
    public void onBackClicked(ActionEvent actionEvent) {
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(new Scene(fxmlLoader.load(), 335, 720));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onPublishButtonClick(ActionEvent actionEvent) {
    }
}
