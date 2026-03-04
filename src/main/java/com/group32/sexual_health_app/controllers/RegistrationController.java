package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.services.AuthService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class RegistrationController {

    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private ComboBox<String> sexualityCombo;
    @FXML private ComboBox<String> genderCombo;
    @FXML private TextField addressField;

    @FXML
    public void initialize() {
        sexualityCombo.getItems().addAll("Heterosexual", "Gay", "Lesbian", "Bisexual", "Prefer not to say");
        genderCombo.getItems().addAll("Male", "Female", "Non-binary", "Other");
    }

    @FXML
    protected void onRegisterButtonClick() {
        if (passwordField.getText().isEmpty() || !passwordField.getText().equals(confirmPasswordField.getText())) {
            showAlert("Validation Error", "Passwords do not match or are empty.");
            return;
        }
        if (emailField.getText().isEmpty()) {
            showAlert("Validation Error", "Email is required.");
            return;
        }

        String sexuality = sexualityCombo.getValue() != null ? sexualityCombo.getValue() : "";
        String gender = genderCombo.getValue() != null ? genderCombo.getValue() : "";
        String address = addressField.getText() != null ? addressField.getText().trim() : "";

        if (!address.isEmpty()) {
            String ukPostcodeRegex = ".*[A-Za-z]{1,2}[0-9][A-Za-z0-9]?\\s?[0-9][A-Za-z]{2}\\s*";
            if (address.length() < 10 || !address.contains(",") || !address.matches(ukPostcodeRegex)) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Invalid Address");
                errorAlert.setHeaderText("That address doesn't look quite right.");
                errorAlert.setContentText("Please enter a full address including a comma and a valid postcode.\n\nExample: 52 Portswood Road, Southampton, SO14 4GH");
                errorAlert.showAndWait();
                return;
            }
        }

        boolean success = AuthService.getInstance().signUp(
                emailField.getText(),
                passwordField.getText(),
                usernameField.getText(), // Passing username to Service
                firstNameField.getText(),
                lastNameField.getText(),
                sexuality,
                gender,
                address,
                false,
                false
        );

        if (success) {
            showAlert("Success", "Registration successful! Please login.");
            onBackToLoginClick();
        } else {
            showAlert("Registration Failed", "Could not register user. Please try again.");
        }
    }

    @FXML
    protected void onBackToLoginClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("login-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
