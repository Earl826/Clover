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
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;

public class UserTestHubController {

    @FXML private VBox orderStatus;
    @FXML private Label addressLabel;
    @FXML private Label statusLabel;
    private String kitName;
    private String status;

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getUser();

        OrderService.getInstance().getOrderByUserId(currentUser.getUserId()).thenAccept(orders -> {

            Platform.runLater(() -> {
                if (orders != null && !orders.isEmpty()) {

                    // Grab the most recent order
                    Order latestOrder = orders.get(orders.size() - 1);

                    // Set the status
                    status = latestOrder.getStatus();
                    statusLabel.setText("Status: " + status);

                    String userAddress = currentUser.hasAddress() ? currentUser.getAddress() : "your saved address";
                    addressLabel.setText("Testing kit en route to:\n" + userAddress);

                    if (latestOrder.getKit() != null) {
                        kitName = latestOrder.getKit().getTestType();
                    }

                    orderStatus.setVisible(true);
                    orderStatus.setManaged(true);
                }
            });
        });
    }

    @FXML
    public void handleTapForDetails() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Order Details");
        alert.setHeaderText(null);
        alert.setContentText("Kit Type: " + kitName + "\nCurrent Status: " + status);
        alert.showAndWait();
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