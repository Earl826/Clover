package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;


// this is just a controller from the initial project setup that ive been testing things in
// feel free to delete once we have an actual interface set up
public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
        authService.login("e@e.com", "password");
    }

    public UserService userService = new UserService();
    public AuthService authService = new AuthService();



}