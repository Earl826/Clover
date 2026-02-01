package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static javafx.collections.FXCollections.observableArrayList;

public class KnowledgeBaseController {

    private List<Article> allArticles = new ArrayList<>();
    private ObservableList<String> filteredArticleTitles = observableArrayList();

    @FXML private ListView<String> tagListView;
    @FXML private ListView<String> articleListView;
    @FXML private Label headerText;
    @FXML private javafx.scene.layout.VBox filterContainer;

    @FXML
    public void initialize() {
        Tag stiTestTag = new Tag("STI Testing");
        Tag contraceptionTag = new Tag("Contraception");
        Tag heteroTag = new Tag("Heterosexual");
        Tag clinicInfoTag = new Tag("Clinic Information");

        Article a1 = new Article("How to get tested", "Navigate to the testing hub...");
        a1.addTag(stiTestTag);
        a1.addTag(clinicInfoTag);

        Article a2 = new Article("Types of Contraception", "There are many options...");
        a2.addTag(contraceptionTag);

        allArticles.addAll(Arrays.asList(a1, a2));

        tagListView.getItems().addAll("STI Testing", "Contraception", "Heterosexual", "Clinic information");

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());

        tagListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null){
                System.out.println("Selected tag: " + newValue);
                headerText.setText("Articles for: " + newValue);
            }
        });

        tagListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filterArticlesByTag(newVal);
            }
        });
    }

    @FXML
    protected void onFilterButtonClick() {
        filterContainer.setVisible(!filterContainer.isVisible());
    }

    @FXML
    private void filterArticlesByTag(String tagName) {
        filteredArticleTitles.clear();

        for (Article article : allArticles) {
            for (Tag tag : article.getTags()) {
                if (tag.getName().equals(tagName)) {
                    filteredArticleTitles.add(article.getTitle());
                }
            }
        }
        filteredArticleTitles.sort(null);
        articleListView.setItems(filteredArticleTitles);
    }
}