package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class WelcomeController {
    @FXML
    private Label welcomeLabel;

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getUser();

        if (currentUser != null) {
            if (currentUser.isGuest()) {
                welcomeLabel.setText("Welcome, Guest");
            } else {
                welcomeLabel.setText("Welcome, " + currentUser.getFirstName());
            }
        }
    }
}
