package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
    }

    public UserService userService = new UserService();


}