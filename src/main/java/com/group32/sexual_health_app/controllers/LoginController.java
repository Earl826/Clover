package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.UUID;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordTextField;
    @FXML private CheckBox showPasswordCheckBox;

    @FXML
    public void initialize() {
        passwordTextField.textProperty().bindBidirectional(passwordField.textProperty());

        showPasswordCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue) {
                passwordTextField.setVisible(true);
                passwordTextField.setManaged(true);
                passwordField.setVisible(false);
                passwordField.setManaged(false);
            } else {
                passwordTextField.setVisible(false);
                passwordTextField.setManaged(false);
                passwordField.setVisible(true);
                passwordField.setManaged(true);
            }
        });
    }

    @FXML
    protected void onLoginButtonClick() {
        String email = usernameField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Please enter both username/email and password.");
            return;
        }

        boolean success = AuthService.getInstance().login(email, password);

        if (success) {
            navigateToMain();
        } else {
            showAlert("Login Failed", "Invalid credentials. Please try again.");
        }
    }

    @FXML
    protected void onRegisterButtonClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("registration-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onForgotPasswordClick() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("reset-password-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    protected void onGuestButtonClick() {
        User guestUser = new User(UUID.randomUUID(), "Guest", "Guest", "", "", false, true, null);
        UserSession.initialize(null, guestUser);
        navigateToMain();}

    private void navigateToMain() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("welcome-page-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
