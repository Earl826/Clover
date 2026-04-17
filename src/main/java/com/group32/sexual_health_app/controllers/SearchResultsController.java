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
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import static javafx.collections.FXCollections.observableArrayList;

public class SearchResultsController {

    @FXML private ListView<String> articleListView;
    @FXML private ListView<String> orderListView;

    private List<Article> allArticles;
    private List<Order> allOrders;

    private ObservableList<String> filteredArticleTitles = observableArrayList();
    private ObservableList<String> filteredOrderStrings = observableArrayList();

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

        articleListView.setOnMouseClicked(event -> {
            String selectedTitle = articleListView.getSelectionModel().getSelectedItem();
            if (selectedTitle != null && allArticles != null) {
                String realTitle = selectedTitle.replace(" (DRAFT)", "");
                allArticles.stream().filter(a -> a.getTitle().equals(realTitle)).findFirst().ifPresent(this::openArticleView);
            }
        });

        orderListView.setOnMouseClicked(event -> {
            String selectedOrderString = orderListView.getSelectionModel().getSelectedItem();
            if (selectedOrderString != null && allOrders != null) {
                User clickUser = UserSession.getInstance().getUser();
                boolean clickIsAdmin = clickUser != null && clickUser.isAdmin();
                allOrders.stream()
                        .filter(o -> {
                            String matchString;
                            if (clickIsAdmin) {
                                matchString = "Order #" + o.getID() + " - Status: " + o.getStatus();
                            } else {
                                String kitName = (o.getKit() != null) ? o.getKit().getTestType() : "Custom Kit";
                                String userAddress = clickUser.hasAddress() ? clickUser.getAddress() : "your saved address";
                                matchString = kitName + " - Delivered to: " + o.getAddress();
                            }
                            return matchString.equals(selectedOrderString);
                        })
                        .findFirst()
                        .ifPresent(this::openOrderExpandedView);
            }
        });
    }

    private void updateSearchResults() {
        filteredArticleTitles.clear();
        filteredOrderStrings.clear();

        String currentQuery = SearchState.getInstance().getSearchQuery();

        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (allArticles != null) {
            allArticles.stream()
                    .filter(a -> (!a.isDraft() || isAdmin) && FuzzySearch.isMatch(currentQuery, a.getTitle()))
                    .map(a -> a.getTitle() + (a.isDraft() ? " (DRAFT)" : ""))
                    .forEach(filteredArticleTitles::add);
        }
        filteredArticleTitles.sort(null);
        articleListView.setItems(filteredArticleTitles);

        if (allOrders != null) {
            allOrders.stream()
                    .filter(o -> {
                        String orderString;
                        if (isAdmin) {
                            orderString = "Order #" + o.getID() + " - Status: " + o.getStatus();
                        } else {
                            String kitName = (o.getKit() != null) ? o.getKit().getTestType() : "Custom Kit";
                            String userAddress = currentUser.hasAddress() ? currentUser.getAddress() : "your saved address";
                            orderString = kitName + " - Delivered to: " + o.getAddress();
                        }
                        return currentQuery == null || currentQuery.trim().isEmpty() || FuzzySearch.isMatch(currentQuery, orderString);
                    })
                    .map(o -> {
                        if (isAdmin) {
                            return "Order #" + o.getID() + " - Status: " + o.getStatus();
                        } else {
                            String kitName = (o.getKit() != null) ? o.getKit().getTestType() : "Custom Kit";
                            String userAddress = currentUser.hasAddress() ? currentUser.getAddress() : "your saved address";
                            return kitName + " - Delivered to: " + o.getAddress();
                        }
                    })
                    .forEach(filteredOrderStrings::add);
        }
        orderListView.setItems(filteredOrderStrings);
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

            ((Stage) articleListView.getScene().getWindow()).setScene(scene);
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

                ((Stage) orderListView.getScene().getWindow()).setScene(scene);
            } else {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/user-testhub-view.fxml"));
                Scene scene = new Scene(loader.load(), 335, 720);
                ThemeManager.applyTheme(scene);
                ((Stage) orderListView.getScene().getWindow()).setScene(scene);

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
