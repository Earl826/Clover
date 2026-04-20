package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import com.group32.sexual_health_app.services.OrderService;
import com.group32.sexual_health_app.utils.FuzzySearch;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.UserSession;
import com.group32.sexual_health_app.utils.ThemeManager;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import static javafx.collections.FXCollections.observableArrayList;

public class SearchResultsController {

    @FXML private VBox articleListContainer;
    @FXML private VBox orderListContainer;

    private List<Article> allArticles;
    private List<Order> allOrders;

    @FXML
    public void initialize() {
        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        try {
            allArticles = KnowledgeBaseService.getInstance().getArticles().get();
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            if (isAdmin) {
                allOrders = OrderService.getInstance().getAllOrders().get();
            } else if (currentUser != null) {
                allOrders = OrderService.getInstance().getOrderByUserId(currentUser.getUserId()).get();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        updateSearchResults();
        SearchState.getInstance().searchQueryProperty().addListener((obs, old, val) -> updateSearchResults());
    }

    private void updateSearchResults() {
        articleListContainer.getChildren().clear();
        orderListContainer.getChildren().clear();

        String currentQuery = SearchState.getInstance().getSearchQuery();

        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (allArticles != null) {
            allArticles.stream()
                    .filter(a -> (!a.isDraft() || isAdmin) && FuzzySearch.isMatch(currentQuery, a.getTitle()))
                    .sorted((a1, a2) -> a1.getTitle().compareToIgnoreCase(a2.getTitle()))
                    .forEach(a -> {
                        String displayTitle = a.getTitle() + (a.isDraft() ? " (DRAFT)" : "");
                        Label label = createListLabel(displayTitle);
                        label.setOnMouseClicked(event -> openArticleView(a));
                        articleListContainer.getChildren().add(label);
                    });
        }

        if (allOrders != null) {
            allOrders.stream()
                    .filter(o -> {
                        String orderString = getOrderDisplayString(o, isAdmin, currentUser);
                        return currentQuery == null || currentQuery.trim().isEmpty() || FuzzySearch.isMatch(currentQuery, orderString);
                    })
                    .forEach(o -> {
                        String displayString = getOrderDisplayString(o, isAdmin, currentUser);
                        Label label = createListLabel(displayString);
                        label.setOnMouseClicked(event -> openOrderExpandedView(o));
                        orderListContainer.getChildren().add(label);
                    });
        }
    }

    private String getOrderDisplayString(Order o, boolean isAdmin, User currentUser) {
        if (isAdmin) {
            return "Order #" + o.getID() + " - Status: " + o.getStatus();
        } else {
            String kitName = (o.getKit() != null) ? o.getKit().getTestType() : "Custom Kit";
            return kitName + " - Delivered to: " + o.getAddress();
        }
    }

    private Label createListLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("list-cell");
        label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle("-fx-padding: 10px; -fx-cursor: hand;");
        return label;
    }

    private void openArticleView(Article article) {
        try {
            String fxmlFile = article.isDraft() ? "editor-view.fxml" : "article-view.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/" + fxmlFile));
            Scene scene = new Scene(loader.load(), 335, 720);
            ThemeManager.applyTheme(scene);

            if (article.isDraft()) {
                ((EditorViewController) loader.getController()).setDraft(article);
            } else {
                ((ArticleViewController) loader.getController()).setArticleData(article);
            }

            ((Stage) articleListContainer.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void openOrderExpandedView(Order order) {
        try {
            User currentUser = UserSession.getInstance().getUser();
            boolean isAdmin = currentUser != null && currentUser.isAdmin();

            if (isAdmin) {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/update-order-view.fxml"));
                Scene scene = new Scene(loader.load(), 335, 720);
                ThemeManager.applyTheme(scene);

                ((UpdateOrderController) loader.getController()).setOrderData(order);

                ((Stage) orderListContainer.getScene().getWindow()).setScene(scene);
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/user-testhub-view.fxml"));
                Scene scene = new Scene(loader.load(), 335, 720);
                ThemeManager.applyTheme(scene);
                ((Stage) orderListContainer.getScene().getWindow()).setScene(scene);

                String kitName = (order.getKit() != null) ? order.getKit().getTestType() : "Custom Kit";
                String status = (order.getStatus() != null) ? order.getStatus().toString() : "Ordered";

                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Order Details");
                alert.setHeaderText(null);
                alert.setContentText("Kit Type: " + kitName + "\nCurrent Status: " + status);
                alert.showAndWait();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
