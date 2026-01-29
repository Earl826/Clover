package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.UserService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;


// this is just a controller from the initial project setup that ive been testing things in
// feel free to delete once we have an actual interface set up
public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    private ListView<String> tagListView;

    @FXML
    public void initialize(){
        tagListView.getItems().addAll("STI Testing", "Contraception", "Heterosexual", "Homosexual", "Male", "Female", "Transgender", "Clinic information");
    }

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
        authService.login("e@e.com", "password");
        authService.signUp("jd@emai.com", "123", "john", "doe", false, true);
    }

    public UserService userService = UserService.getInstance();
    public AuthService authService = AuthService.getInstance();



}