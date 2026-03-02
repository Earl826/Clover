package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.TestKitService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class OrderKitController {

    @FXML private Label mainKitNameLabel;
    @FXML private Label mainKitDescLabel;
    @FXML private Button mainSelectButton;
    @FXML private Button otherKitsButton;

    private TestingKit mainKit;
    private TestingKit currentlySelectedKit;
    private List<TestingKit> remainingKits; // Stores the other kits for the popup

    @FXML
    public void initialize() {
        TestKitService.getInstance().getTestKits().thenAccept(kits -> {
            Platform.runLater(() -> {
                if (kits != null && !kits.isEmpty()) {
                    setupKits(kits);
                }
            });
        });
    }

    private void setupKits(List<TestingKit> kits) {
        mainKit = kits.stream()
                .filter(k -> k.getTestType().equalsIgnoreCase("Full STI Screen"))
                .findFirst()
                .orElse(kits.get(0));
        mainKitNameLabel.setText(mainKit.getTestType());
        mainKitDescLabel.setText(mainKit.getDescription());

        // Save the rest of the kits for the popup menu
        remainingKits = kits.stream()
                .filter(k -> !k.getID().equals(mainKit.getID()))
                .collect(Collectors.toList());
    }

    @FXML
    public void handleMainKitSelect() {
        currentlySelectedKit = mainKit;
        otherKitsButton.setText("Other testing kits >"); // Reset the other kits button
        mainSelectButton.setText("Selected");
        mainSelectButton.setStyle("-fx-background-color: #004D4F; -fx-text-fill: white; -fx-background-radius: 5; -fx-font-weight: bold; -fx-cursor: hand;");
    }

    @FXML
    public void handleOtherKitsSelect() {
        if (remainingKits == null || remainingKits.isEmpty()) return;
        // Pop open a dialog
        ChoiceDialog<TestingKit> dialog = new ChoiceDialog<>(remainingKits.get(0), remainingKits);
        dialog.setTitle("Other Testing Kits");
        dialog.setHeaderText("Select an alternative testing kit");
        dialog.setContentText("Available kits:");

        Optional<TestingKit> result = dialog.showAndWait();

        result.ifPresent(selectedKit -> {
            currentlySelectedKit = selectedKit;

            // Deselect the top kit
            mainSelectButton.setText("Select");
            mainSelectButton.setStyle("-fx-background-color: #00897b; -fx-text-fill: white; -fx-background-radius: 5; -fx-font-weight: bold; -fx-cursor: hand;");

            // Update the flat button to show what they picked
            otherKitsButton.setText("Selected: " + selectedKit.getTestType());
        });
    }
}
