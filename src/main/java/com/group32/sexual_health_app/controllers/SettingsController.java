package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Settings;
import com.group32.sexual_health_app.services.SettingsService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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

    @FXML private Label statusLabel;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        settingsService = SettingsService.getInstance();

        hourSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 9));
        minuteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0));

        Settings s = settingsService.getSettings().get();

        notificationsEnabledCheckBox.setSelected(s.isNotificationsEnabled());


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


        settingsService.saveSettings(s).get();
        statusLabel.setText("Saved ✓");
    }

    @FXML
    private void onResetClick() throws ExecutionException, InterruptedException {
        Settings s = settingsService.resetToDefaults().get();

        notificationsEnabledCheckBox.setSelected(s.isNotificationsEnabled());


        updateNotifControls();
        updatePinControls();

        statusLabel.setText("Reset");
    }
    @FXML
    private void openPrivacyPolicy() {
        try {
            String url = "https://drive.google.com/file/d/1dF2P7a929vMWW_JTlr1_yAHtEAF5tIfi/view?usp=drive_link"; // <-- replace

            java.awt.Desktop.getDesktop().browse(new java.net.URI(url));

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Could not open privacy policy");
        }
    }
}

