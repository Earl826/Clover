package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Order;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class PrivateResultViewerController {

    @FXML private Label testTypeLabel;
    @FXML private Label statusLabel;
    @FXML private Label resultLabel;
    @FXML private Button revealButton;

    private String resultString;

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
    }

    @FXML
    private void toggleResult(ActionEvent event) {
        if (revealButton.getText().equals("Reveal Result")) {
            resultLabel.setText(resultString);
            resultLabel.setStyle("-fx-background-color: #fff9c4; -fx-padding: 10; -fx-background-radius: 5; -fx-text-fill: #d32f2f;");
            revealButton.setText("Hide Result");
        } else {
            resultLabel.setText("HIDDEN FOR PRIVACY");
            resultLabel.setStyle("-fx-background-color: #e0e0e0; -fx-padding: 10; -fx-background-radius: 5; -fx-text-fill: black;");
            revealButton.setText("Reveal Result");
        }
    }
}
