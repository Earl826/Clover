package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class UserTestHubController {

    @FXML private VBox orderStatus;
    @FXML private Label kitNameLabel;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getUser();

        OrderService.getInstance().getOrderByUserId(currentUser.getUserId()).thenAccept(orders -> {

            Platform.runLater(() -> {
                if (orders != null && !orders.isEmpty()) {

                    // Grab the most recent order
                    Order latestOrder = orders.get(orders.size() - 1);

                    if (latestOrder.getKit() != null) {
                        kitNameLabel.setText(latestOrder.getKit().getTestType());
                    } else {
                        kitNameLabel.setText("Custom Kit");
                    }

                    // Set the status
                    statusLabel.setText(latestOrder.getStatus());
                    orderStatus.setVisible(true);
                    orderStatus.setManaged(true);
                }
            });
        });
    }

    @FXML
    public void openOrderKitPage(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("order-kit-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();

            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}