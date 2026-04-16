package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.TestKitService;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class TestkitCreatorController {
    public TestKitService tkService;

    @FXML private TextField nameField;
    @FXML private TextArea descField;

    @FXML
    public void onBackClicked(ActionEvent actionEvent) {
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onPublishButtonClick(ActionEvent actionEvent) {
        TestingKit newKit = new TestingKit(nameField.getText(), descField.getText());
        tkService = TestKitService.getInstance();
        tkService.upsertTestKit(newKit);

        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) nameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
