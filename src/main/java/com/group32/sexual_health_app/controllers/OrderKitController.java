package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.TestKitService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;

import java.util.List;
import java.util.stream.Collectors;

public class OrderKitController {

    @FXML private Label mainKitNameLabel;
    @FXML private Label mainKitDescLabel;
    @FXML private Button mainSelectButton;
    @FXML private ComboBox<TestingKit> otherKits;
    private TestingKit mainKit;
    private TestingKit currentlySelectedKit;

    @FXML
    public void initialize() {
        // Fetch kits from the database
        TestKitService.getInstance().getTestKits().thenAccept(kits -> {
            Platform.runLater(() -> {
                if (kits != null && !kits.isEmpty()) {
                    setupKits(kits);
                }
            });
        });

        // Format the dropdown to look nice
        setupComboBoxFormatting();

        // Listen for when the user selects something from the dropdown
        otherKits.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                currentlySelectedKit = newVal;
                resetMainButton(); // Deselect the main kit select button
            }
        });
    }

    private void setupKits(List<TestingKit> kits) {
        // Find the full STI screen from the DB
        mainKit = kits.stream().filter(k -> k.getTestType().equalsIgnoreCase("Full STI Screen")).findFirst().orElse(kits.get(0));

        // Set the UI labels
        mainKitNameLabel.setText(mainKit.getTestType());
        mainKitDescLabel.setText(mainKit.getDescription());

        // Put everything except the main kit into the dropdown
        List<TestingKit> remainingKits = kits.stream().filter(k -> !k.getID().equals(mainKit.getID())).collect(Collectors.toList());

        otherKits.getItems().setAll(remainingKits);
    }

    @FXML
    public void handleMainKitSelect() {
        currentlySelectedKit = mainKit;

        // Change button to dark teal and update text
        mainSelectButton.setText("Selected");
        mainSelectButton.setStyle("-fx-background-color: #004D4F; -fx-text-fill: white; -fx-background-radius: 5; -fx-font-weight: bold; -fx-cursor: hand;");

        // Clear the dropdown selection if they had one
        otherKits.getSelectionModel().clearSelection();
    }

    private void resetMainButton() {
        // Revert button to grey
        mainSelectButton.setText("Select");
        mainSelectButton.setStyle("-fx-background-color: #D3D3D3; -fx-text-fill: white; -fx-background-radius: 5; -fx-font-weight: bold; -fx-cursor: hand;");
    }

    // Cell factory for dropdown list
    private void setupComboBoxFormatting() {
        otherKits.setCellFactory(lv -> new ListCell<TestingKit>() {
            @Override
            protected void updateItem(TestingKit kit, boolean empty) {
                super.updateItem(kit, empty);
                if (empty || kit == null) {
                    setText(null);
                } else {
                    setText(kit.getTestType() + " - " + kit.getDescription());
                }
            }
        });

        // Format what is shown after you select it and the menu closes
        otherKits.setButtonCell(new ListCell<TestingKit>() {
            @Override
            protected void updateItem(TestingKit kit, boolean empty) {
                super.updateItem(kit, empty);
                if (empty || kit == null) {
                    setText(null);
                } else {
                    setText(kit.getTestType());
                }
            }
        });
    }
}
