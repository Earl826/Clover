package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Order;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminTestDashboardController {
    private List<Order> allOrders = new ArrayList<>();

    @FXML private ListView<String> testListView;

    public void initialize() {
        //Get tests from database
        testListView.setOnMouseClicked(event -> {
            String selectedTitle = testListView.getSelectionModel().getSelectedItem();
            if (selectedTitle != null) {
                Order selectedOrder = allOrders.stream()
                        .filter(k -> k.getID().toString().equals(selectedTitle))
                        .findFirst()
                        .orElse(null);

                if (selectedOrder != null) {
                    try {
                        openTestKitView(selectedOrder);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void openTestKitView(Order order) throws IOException {

    }
}
