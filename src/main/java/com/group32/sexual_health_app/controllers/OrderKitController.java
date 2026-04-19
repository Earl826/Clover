package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.services.TestKitService;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import com.group32.sexual_health_app.services.UserService;
import com.group32.sexual_health_app.SexualHealthApp;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.Alert;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.concurrent.CompletableFuture;

public class OrderKitController {

    @FXML
    private Label mainKitNameLabel;
    @FXML
    private Label mainKitDescLabel;
    @FXML
    private Button mainSelectButton;
    @FXML
    private Button otherKitsButton;
    @FXML
    private Label addressLabel;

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

        setupAddressDisplay();
    }

    private void setupKits(List<TestingKit> kits) {
        mainKit = kits.stream().filter(k -> k.getTestType().equalsIgnoreCase("Full STI Screen")).findFirst().orElse(kits.get(0));
        mainKitNameLabel.setText(mainKit.getTestType());
        mainKitDescLabel.setText(mainKit.getDescription());

        // Save the rest of the kits for the popup menu
        remainingKits = kits.stream().filter(k -> !k.getID().equals(mainKit.getID())).collect(Collectors.toList());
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

            // Update the button to show what they picked
            otherKitsButton.setText("Selected: " + selectedKit.getTestType());
        });
    }

    private void setupAddressDisplay() {
        User currentUser = UserSession.getInstance().getUser();

        if (currentUser != null && currentUser.hasAddress() && !currentUser.getAddress().trim().isEmpty()) {
            addressLabel.setText(currentUser.getAddress());
            addressLabel.setStyle("-fx-text-fill: #666666;");
        } else {
            addressLabel.setText("Please enter an address for delivery");
            addressLabel.setStyle("-fx-text-fill: #d32f2f; -fx-font-style: italic;"); // Red and italic to grab attention
        }
    }

    @FXML
    public void handleEditAddress() {
        User currentUser = UserSession.getInstance().getUser();
        String currentAddress = (currentUser != null && currentUser.hasAddress()) ? currentUser.getAddress() : "";

        TextInputDialog dialog = new TextInputDialog(currentAddress);
        dialog.setTitle("Delivery Address");
        dialog.setHeaderText("Update your delivery address");
        dialog.setContentText("Address:");

        Optional<String> result = dialog.showAndWait();

        result.ifPresent(newAddress -> {
            String trimmedAddress = newAddress.trim();
            // Requires > 10 characters, at least one comma, and a UK-style postcode anywhere inside it
            String postcodeRegex = ".*[A-Za-z]{1,2}[0-9][A-Za-z0-9]?\\s?[0-9][A-Za-z]{2}\\s*";
            if (trimmedAddress.length() < 10 || !trimmedAddress.contains(",") || !trimmedAddress.matches(postcodeRegex)) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Invalid Address");
                errorAlert.setHeaderText("That address doesn't look quite right.");
                errorAlert.setContentText("Please enter a full address including a comma and a valid postcode.\n\nExample: 52 Portswood Road, Southampton, SO14 4GH");
                errorAlert.showAndWait();
                return;
            }

            addressLabel.setText("Updating...");
            addressLabel.setStyle("-fx-text-fill: #00897b;");

            // Send the address to the DB
            CompletableFuture.supplyAsync(() -> {
                return UserService.getInstance().updateUserAddress(trimmedAddress);
            }).thenAccept(success -> {
                Platform.runLater(() -> {
                    if (success) {
                        setupAddressDisplay();
                    } else {
                        Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to save address. Please try again.");
                        alert.showAndWait();
                        setupAddressDisplay();
                    }
                });
            });
        });
    }

    @FXML
    public void handleConfirmOrder() {
        User currentUser = UserSession.getInstance().getUser();

        // Check if the user has an address
        if (currentUser == null || !currentUser.hasAddress() || currentUser.getAddress().trim().isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Missing Information");
            alert.setHeaderText(null);
            alert.setContentText("Please provide a delivery address before confirming your order.");
            alert.showAndWait();
            return;
        }

        TestingKit kitToOrder = (currentlySelectedKit != null) ? currentlySelectedKit : mainKit;

        // Create the Order object
        Order pendingOrder = new Order(currentUser, kitToOrder);

        // Send it to the DB
        OrderService.getInstance().upsertOrder(pendingOrder);

        // Show order confirmation
        Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
        successAlert.setTitle("Order Confirmed");
        successAlert.setHeaderText("Order Placed Successfully!");
        successAlert.setContentText("Your " + kitToOrder.getTestType() + " testing kit is being prepared and will be shipped to: " + currentUser.getAddress());
        successAlert.showAndWait();

        // Go back to Test Hub
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("user-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) mainSelectButton.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onBackClicked(ActionEvent event){
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("user-testhub-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setCurrentlySelectedKit(TestingKit kit) {
        currentlySelectedKit = kit;
        otherKitsButton.setText("Selected: " + currentlySelectedKit.getTestType());
    }
}
