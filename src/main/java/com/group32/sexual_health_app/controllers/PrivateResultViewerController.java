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
}
