package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.UserService;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

public class ResetPasswordController {

    public Button loginButton;
    public TextField passwordField;
    public TextField passwordConfirmField;
    @FXML private TextField codeField;
    @FXML private TextField emailField;

    private static String email;

    @FXML
    protected void onResetButtonClick() {

        String password = passwordField.getText();
        String confirmPassword = passwordConfirmField.getText();

        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showAlert("Validation Error", "Please fill in all fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showAlert("Validation Error", "Passwords do not match.");
            return;
        }

        boolean result = AuthService.getInstance().updatePassword(password);

        if (!result){
            showAlert("Error", "Failed to update password.");
            return;
        }

        showAlert("Success", "Password reset successfully. Please login.");

        UserSession.clear();

        onBackToLoginClick();


    }

    @FXML
    protected void onBackToLoginClick() {

        UserSession.clear();

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("login-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) loginButton.getScene().getWindow();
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

    public void onCodeSendButtonClick(ActionEvent actionEvent) {

        if (!emailField.getText().isEmpty() ) {

            boolean result = AuthService.getInstance().sendPasswordResetEmail(emailField.getText());
            if (result) {
                email = emailField.getText();

                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("reset-password-code-view.fxml"));
                    Scene scene = new Scene(fxmlLoader.load(), 335, 720);
                    ThemeManager.applyTheme(scene);
                    Stage stage = (Stage) loginButton.getScene().getWindow();
                    stage.setScene(scene);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            else{
                showAlert("Error", "Please enter a valid email address.");
            }



        }


    }

    public void onSubmitButtonClick(ActionEvent actionEvent) {

        boolean result = AuthService.getInstance().verifyRecoveryCode(email, codeField.getText());
        if (result) {
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("reset-password-password-view.fxml"));
                Scene scene = new Scene(fxmlLoader.load(), 335, 720);
                ThemeManager.applyTheme(scene);
                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.setScene(scene);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        else {
            showAlert("Error", "Invalid OPT code.");
        }

    }
}
