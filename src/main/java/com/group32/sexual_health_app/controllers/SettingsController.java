package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Settings;
import com.group32.sexual_health_app.services.SettingsService;
import com.group32.sexual_health_app.services.UserService;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import java.util.Optional;
import java.awt.Desktop;
import java.net.URI;


import java.util.concurrent.ExecutionException;

public class SettingsController {

    private SettingsService settingsService;

    @FXML private CheckBox notificationsEnabledCheckBox;
    @FXML private Spinner<Integer> hourSpinner;
    @FXML private Spinner<Integer> minuteSpinner;
    @FXML private CheckBox hideSensitiveNotifsCheckBox;

    @FXML private CheckBox appLockCheckBox;
    @FXML private PasswordField pinField;

    @FXML private Button deleteButton;
    @FXML private Separator deleteSeparator;
    @FXML private Label statusLabel;

    @FXML private CheckBox highContrastCheckBox;
    @FXML private ComboBox<String> fontSizeCombo;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        User currentUser = UserSession.getInstance().getUser();
        if (currentUser != null && currentUser.isGuest()) {
            deleteButton.setVisible(false);
            deleteButton.setManaged(false);
            deleteSeparator.setVisible(false);
            deleteSeparator.setManaged(false);
        }

        settingsService = SettingsService.getInstance();

        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        Settings s = settingsService.getSettings().get();

        notificationsEnabledCheckBox.setSelected(s.isNotificationsEnabled());

        fontSizeCombo.getItems().addAll("Default", "Large", "Extra Large");
        highContrastCheckBox.setSelected(s.isHighContrastEnabled());
        fontSizeCombo.setValue(s.getFontSize() != null ? s.getFontSize() : "Default");


        updateNotifControls();
        updatePinControls();

        notificationsEnabledCheckBox.selectedProperty().addListener((_, __, ___) -> updateNotifControls());
        appLockCheckBox.selectedProperty().addListener((_, __, ___) -> updatePinControls());
    }

    private void updateNotifControls() {
        boolean enabled = notificationsEnabledCheckBox.isSelected();
        hourSpinner.setDisable(!enabled);
        minuteSpinner.setDisable(!enabled);
        hideSensitiveNotifsCheckBox.setDisable(!enabled);
    }

    private void updatePinControls() {
        boolean enabled = appLockCheckBox.isSelected();
        pinField.setDisable(!enabled);
    }

    @FXML
    private void onSaveClick() throws ExecutionException, InterruptedException {
        statusLabel.setText("");

        if (appLockCheckBox.isSelected()) {
            String pin = (pinField.getText() == null) ? "" : pinField.getText().trim();
            if (!pin.matches("\\d{4}")) {
                statusLabel.setText("PIN must be 4 digits");
                return;
            }
        }

        Settings s = new Settings();
        s.setNotificationsEnabled(notificationsEnabledCheckBox.isSelected());

        s.setHighContrastEnabled(highContrastCheckBox.isSelected());
        s.setFontSize(fontSizeCombo.getValue());


        settingsService.saveSettings(s).get();
        statusLabel.setText("Saved ✓");

        Platform.runLater(() -> ThemeManager.applyTheme(statusLabel.getScene()));
    }

    @FXML
    private void onResetClick() throws ExecutionException, InterruptedException {
        Settings s = settingsService.resetToDefaults().get();

        notificationsEnabledCheckBox.setSelected(s.isNotificationsEnabled());

        highContrastCheckBox.setSelected(s.isHighContrastEnabled());
        fontSizeCombo.setValue("Default");


        updateNotifControls();
        updatePinControls();

        statusLabel.setText("Reset");

        Platform.runLater(() -> ThemeManager.applyTheme(statusLabel.getScene()));
    }
    @FXML
    private void openPrivacyPolicy() {
        try {
            String url = "https://drive.google.com/file/d/1dF2P7a929vMWW_JTlr1_yAHtEAF5tIfi/view?usp=drive_link";

            java.awt.Desktop.getDesktop().browse(new java.net.URI(url));

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Could not open privacy policy");
        }
    }
    @FXML
    private void onDeleteAccountClick() {
        Alert confirmAlert = new Alert(Alert.AlertType.WARNING);
        confirmAlert.setTitle("Delete Account");
        confirmAlert.setHeaderText("WARNING: This action is permanent.");
        confirmAlert.setContentText("Are you absolutely sure you want to delete your account?\nAll your orders and other data will be permanently erased.");
        confirmAlert.getDialogPane().setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            statusLabel.setText("Deleting...");
            boolean success = UserService.getInstance().deleteAccount();
            if (success) {
                try {
                    FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("login-view.fxml"));
                    Scene scene = new Scene(fxmlLoader.load(), 335, 720);
                    Stage stage = (Stage) statusLabel.getScene().getWindow();
                    stage.setScene(scene);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR, "Failed to delete account. Please try again later.");
                errorAlert.showAndWait();
                statusLabel.setText("");
            }
        }
    }
}

