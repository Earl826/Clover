package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;

public class PrivateResultViewerController {

    @FXML private Label testTypeLabel;
    @FXML private Label statusLabel;
    @FXML private Label resultLabel;
    @FXML private Button revealButton;

    private String resultString;

    private Order order;

    public void setOrder(Order order) {
        String kitName = (order.getKit() != null) ? order.getKit().getTestType() : "Custom Kit";
        testTypeLabel.setText("Kit Type: " + kitName);
        statusLabel.setText("Status: " + order.getStatus().toString());

        resultString = order.getResult();
        boolean hasResult = (resultString != null && !resultString.trim().isEmpty() && !resultString.equalsIgnoreCase("null"));

        if (hasResult) {
            resultLabel.setText("HIDDEN FOR PRIVACY");
            revealButton.setText("Reveal Result");
            revealButton.setDisable(false);
        } else {
            resultLabel.setText("Result not yet available");
            revealButton.setText("Check Back Later");
            revealButton.setDisable(true);
        }

        this.order = order;
    }

    @FXML
    private void toggleResult(ActionEvent event) {
        resultLabel.getStyleClass().removeAll("result-hidden", "result-revealed");
        if (revealButton.getText().equals("Reveal Result")) {
            resultLabel.setText(resultString);
            resultLabel.getStyleClass().add("result-revealed");
            revealButton.setText("Hide Result");
        } else {
            resultLabel.setText("HIDDEN FOR PRIVACY");
            resultLabel.getStyleClass().add("result-hidden");
            revealButton.setText("Reveal Result");
        }
    }

    public void onLabelClick(ActionEvent actionEvent) {

        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("order-label-view.fxml"));
            javafx.scene.Parent root = fxmlLoader.load();
            OrderLabelController labelController = fxmlLoader.getController();
            labelController.setOrderData(this.order, true);
            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) testTypeLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
