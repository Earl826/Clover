package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.services.AuthService;
import com.group32.sexual_health_app.services.UserService;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import static javafx.collections.FXCollections.observableArrayList;

// this is just a controller from the initial project setup that ive been testing things in
// feel free to delete once we have an actual interface set up
public class HelloController {
    @FXML
    private Label welcomeText;

    @FXML
    private ListView<String> tagListView;
    private List<Article> allArticles = new ArrayList<>();
    private ObservableList<String> filteredArticleTitles = observableArrayList();
    @FXML
    private ListView<String> articleListView;

    @FXML
    public void initialize(){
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

        tagListView.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null){
                System.out.println("Selected tag: " + newValue);
                welcomeText.setText("Articles for: " + newValue);
            }
        });

        tagListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                filterArticlesByTag(newVal);
            }
        });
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

    @FXML
    protected void onHelloButtonClick() {
        welcomeText.setText("Welcome to JavaFX Application!");
        authService.login("e@e.com", "password");
        authService.signUp("jd@emai.com", "123", "john", "doe", false, true);
    }

    public UserService userService = UserService.getInstance();
    public AuthService authService = AuthService.getInstance();



}