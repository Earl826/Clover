package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.FuzzySearch;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class UserTestHubController {

    @FXML private VBox ordersContainer;
    private List<Order> allOrders = new ArrayList<>();

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getUser();

        if (currentUser != null && !currentUser.isGuest()) {
            OrderService.getInstance().getOrderByUserId(currentUser.getUserId()).thenAccept(orders -> {
                if (orders != null && !orders.isEmpty()) {
                    allOrders = orders;
                    // Reverse the list so the newest orders show up at the top
                    Collections.reverse(allOrders);
                    Platform.runLater(this::updateOrderList);
                }
            });
        }

        SearchState.getInstance().searchQueryProperty().addListener((obs, oldVal, newVal) -> updateOrderList());

    }

    private void updateOrderList() {
        Platform.runLater(() -> {
            ordersContainer.getChildren().clear();
            String currentQuery = SearchState.getInstance().getSearchQuery();
            User currentUser = UserSession.getInstance().getUser();

            for (Order order : allOrders) {
                String kitName = (order.getKit() != null) ? order.getKit().getTestType() : "Custom Kit";
                String userAddress = currentUser.hasAddress() ? currentUser.getAddress() : "your saved address";
                String searchString = kitName + " - Delivered to: " + order.getAddress();

                if (currentQuery == null || currentQuery.trim().isEmpty() || FuzzySearch.isMatch(currentQuery, searchString)) {
                    VBox orderCard = createOrderDisplay(order, currentUser);
                    ordersContainer.getChildren().add(orderCard);
                }
            }
        });
    }

    private VBox createOrderDisplay(Order order, User currentUser) {
        VBox card = new VBox();
        card.getStyleClass().add("settings-card");
        card.setStyle("-fx-border-color: #cccccc; -fx-border-width: 2; -fx-border-radius: 8;");

        VBox topSection = new VBox(10.0);
        topSection.setStyle("-fx-padding: 15;");

        String status = (order.getStatus() != null) ? order.getStatus().toString() : "Ordered";
        Label statusLabel = new Label("Status: " + status);
        statusLabel.getStyleClass().add("subtitle-text");
        statusLabel.setWrapText(true);
        statusLabel.setMinHeight(Region.USE_PREF_SIZE);

        String userAddress = currentUser.hasAddress() ? currentUser.getAddress() : "your saved address";
        Label addressLabel = new Label("Testing kit en route to:\n" + order.getAddress());
        addressLabel.getStyleClass().add("article-body-text");
        addressLabel.setWrapText(true);
        addressLabel.setMinHeight(Region.USE_PREF_SIZE);
        topSection.getChildren().addAll(statusLabel, addressLabel);

        Separator separator = new Separator();

        HBox bottomSection = new HBox();
        bottomSection.setAlignment(Pos.CENTER_LEFT);
        bottomSection.setStyle("-fx-padding: 5 15 5 15;");
        bottomSection.setSpacing(15.0);

        ImageView truckIcon = new ImageView();
        try {
            String imagePath = getClass().getResource("/com/group32/sexual_health_app/images/cargo-truck.png").toExternalForm();
            truckIcon.setImage(new Image(imagePath));
            truckIcon.setFitHeight(40.0);
            truckIcon.setFitWidth(40.0);
            truckIcon.setPreserveRatio(true);
            truckIcon.getStyleClass().add("settings-icon");
        } catch (Exception e) {
            System.out.println("Could not load truck icon.");
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button detailsBtn = new Button("Tap for more details >");
        detailsBtn.getStyleClass().add("secondary-button");
        detailsBtn.setWrapText(true);
        detailsBtn.setMinHeight(Region.USE_PREF_SIZE);
        detailsBtn.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        String kitName = (order.getKit() != null) ? order.getKit().getTestType() : "Custom Kit";

        detailsBtn.setOnAction(e -> {
            try {
                FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("private-result-viewer.fxml"));
                Parent root = fxmlLoader.load();

                PrivateResultViewerController controller = fxmlLoader.getController();
                controller.setOrder(order);

                Scene scene = new Scene(root, 335, 450);
                ThemeManager.applyTheme(scene);

                Stage stage = new Stage();
                stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                stage.setScene(scene);
                stage.setResizable(false);
                stage.showAndWait();

            } catch (IOException ex) {
                ex.printStackTrace();
            }
        });

        bottomSection.getChildren().addAll(truckIcon, spacer, detailsBtn);
        card.getChildren().addAll(topSection, separator, bottomSection);
        return card;
    }

    @FXML
    public void openOrderKitPage(ActionEvent event) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("order-kit-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}