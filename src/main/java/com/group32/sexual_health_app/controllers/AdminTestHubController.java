package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminTestHubController {
    private List<Order> allOrders = new ArrayList<>();

    @FXML private ListView<String> orderListView;
    @FXML public Button createTestBtn;

    public void initialize() {
        //Get tests from database
        orderListView.setOnMouseClicked(event -> {
            String selectedTitle = orderListView.getSelectionModel().getSelectedItem();
            if (selectedTitle != null) {
                Order selectedOrder = allOrders.stream()
                        .filter(k -> k.getID().toString().equals(selectedTitle))
                        .findFirst()
                        .orElse(null);

                if (selectedOrder != null) {
                    try {
                        openOrderView(selectedOrder);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void openOrderView(Order order) throws IOException {

    }

    @FXML
    public void onCreateTestClicked(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("testkit-creator-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ((Stage) createTestBtn.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
