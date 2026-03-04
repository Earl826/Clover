package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import com.group32.sexual_health_app.utils.FuzzySearch;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

import static javafx.collections.FXCollections.observableArrayList;

public class SearchResultsController {

    @FXML private ListView<String> articleListView;
    @FXML private Label testResultsPlaceholder;

    private List<Article> allArticles;
    private ObservableList<String> filteredArticleTitles = observableArrayList();

    @FXML
    public void initialize() {
        try {
            allArticles = KnowledgeBaseService.getInstance().getArticles().get();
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
    }

    private void updateSearchResults() {
        filteredArticleTitles.clear();
        String currentQuery = SearchState.getInstance().getSearchQuery();

        testResultsPlaceholder.setText(currentQuery == null || currentQuery.trim().isEmpty() ? "Enter a query to see matching test results." : "Displaying test results");

        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = currentUser != null && currentUser.isAdmin();

        if (allArticles != null) {
            allArticles.stream().filter(a -> (!a.isDraft() || isAdmin) && FuzzySearch.isMatch(currentQuery, a.getTitle())).map(a -> a.getTitle() + (a.isDraft() ? " (DRAFT)" : "")).forEach(filteredArticleTitles::add);
        }

        filteredArticleTitles.sort(null);
        articleListView.setItems(filteredArticleTitles);
    }

    private void openArticleView(Article article) {
        try {
            String fxmlFile = article.isDraft() ? "editor-view.fxml" : "article-view.fxml";
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/" + fxmlFile));
            Scene scene = new Scene(loader.load(), 335, 720);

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
}
