package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.User;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminTestDashboardController {
    private List<Order> allOrders = new ArrayList<>();

    @FXML private ListView<String> orderListView;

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
}
