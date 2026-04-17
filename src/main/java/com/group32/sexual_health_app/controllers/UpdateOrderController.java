package com.group32.sexual_health_app.controllers;
import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.OrderStatus;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.io.IOException;

public class UpdateOrderController {

    @FXML private Label infoLabel;
    @FXML private ComboBox statusChoices;
    @FXML private TextField resultField;

    private Order order;
    private OrderService orderService;

    public void setOrderData(Order order) {
        this.order = order;
        infoLabel.setText("ID:  " + order.getID().toString() +
                "\nOrdered by:  " + order.getOrderedBy().getFullName() +
                "\nTest type:  " + order.getKit() +
                "\nStatus:  " + order.getStatus().toString());

        statusChoices.getItems().addAll(
                "Dispatched",
                "Received",
                "Processing",
                "Processed"
        );
        statusChoices.setPromptText(order.getStatus().toString());
        resultField.disableProperty().bind(statusChoices.valueProperty().map(status -> ! "Processed".equals(status)).orElse(true));
    }

    @FXML
    public void onBackClicked(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) infoLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onSaveButtonClick(ActionEvent actionEvent) {
        if (statusChoices.getValue() != null) {
            String status = statusChoices.getValue().toString();
            orderService = OrderService.getInstance();
            orderService.updateStatus(order.getID(), status);
            if (status == "Processed" && resultField.getText() != null) {
                orderService.updateResult(order.getID(), resultField.getText());
            }
        }
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) infoLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void onLabelClick(ActionEvent actionEvent) {

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("order-label-view.fxml"));
            javafx.scene.Parent root = fxmlLoader.load();
            OrderLabelController labelController = fxmlLoader.getController();
            labelController.setOrderData(this.order, false);
            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) infoLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
