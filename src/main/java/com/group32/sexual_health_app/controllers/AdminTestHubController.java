package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.FuzzySearch;
import com.group32.sexual_health_app.utils.OrderStatus;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import static javafx.collections.FXCollections.observableArrayList;

public class AdminTestHubController {
    private List<Order> allOrders = new ArrayList<>();
    public OrderService orderService;

    @FXML private VBox orderListContainer;
    @FXML public Button createTestBtn;

    public void initialize() throws ExecutionException, InterruptedException {
        orderService = OrderService.getInstance();
        allOrders = orderService.getAllOrders().get();

        updateOrderList();

        SearchState.getInstance().searchQueryProperty().addListener((obs, oldVal, newVal) -> updateOrderList());
    }

    private void updateOrderList() {
        orderListContainer.getChildren().clear();
        String currentQuery = SearchState.getInstance().getSearchQuery();

        for (Order order : allOrders) {
            if (order.getStatus() != OrderStatus.Processed) {
                User orderedBy = order.getOrderedBy();
                String title;
                if (orderedBy == null) {
                    title = order.getID().toString() + ":  Anonymous  -  " + order.getStatus().toString();
                } else {
                    title = order.getID().toString() + ":  " + order.getOrderedBy().getFullName() + "  -  " + order.getStatus().toString();
                }

                if (currentQuery == null || currentQuery.trim().isEmpty() || FuzzySearch.isMatch(currentQuery, title)) {
                    Label orderLabel = new Label(title);
                    orderLabel.setWrapText(true);
                    orderLabel.getStyleClass().add("list-cell");
                    orderLabel.setMaxWidth(Double.MAX_VALUE);
                    orderLabel.setStyle("-fx-padding: 10px; -fx-cursor: hand;");

                    orderLabel.setOnMouseClicked(event -> handleOrderClick(title));

                    orderListContainer.getChildren().add(orderLabel);
                }
            }
        }
    }

    private void handleOrderClick(String selectedTitle) {
        String realTitle = selectedTitle.split(":")[0];
        Order selectedOrder = allOrders.stream()
                .filter(k -> k.getID().toString().equals(realTitle))
                .findFirst()
                .orElse(null);
        if (selectedOrder != null) {
            try {
                openOrderView(selectedOrder);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void openOrderView(Order order) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/update-order-view.fxml"));
        javafx.scene.Parent root = loader.load();
        UpdateOrderController controller = loader.getController();
        controller.setOrderData(order);

        Scene scene = new Scene(root, 335, 720);
        ThemeManager.applyTheme(scene);
        Stage stage = (Stage) createTestBtn.getScene().getWindow();
        stage.setScene(scene);
    }

    @FXML
    public void onCreateTestClicked(ActionEvent actionEvent) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("testkit-creator-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) createTestBtn.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onScanQrClicked(javafx.event.ActionEvent actionEvent) {
        try {
            javafx.fxml.FXMLLoader fxmlLoader = new javafx.fxml.FXMLLoader(
                    com.group32.sexual_health_app.SexualHealthApp.class.getResource("qr-scanner-view.fxml")
            );
            javafx.scene.Parent root = fxmlLoader.load();
            javafx.scene.Scene scene = new javafx.scene.Scene(root, 335, 720);

            com.group32.sexual_health_app.utils.ThemeManager.applyTheme(scene);

            javafx.stage.Stage stage = (javafx.stage.Stage) createTestBtn.getScene().getWindow();
            stage.setScene(scene);

        } catch (java.io.IOException e) {
            e.printStackTrace();
        }
    }
}
