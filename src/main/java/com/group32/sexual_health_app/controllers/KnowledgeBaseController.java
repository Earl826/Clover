package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import com.group32.sexual_health_app.utils.UserSession;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.FuzzySearch;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ExecutionException;

import static javafx.collections.FXCollections.observableArrayList;

public class KnowledgeBaseController {


    private List<Article> allArticles = new ArrayList<>();
    private ObservableList<String> filteredArticleTitles = observableArrayList();
    private Set<String> selectedTags = new HashSet<>();

    public KnowledgeBaseService kbService;

    @FXML private ListView<String> tagListView;
    @FXML private ListView<String> articleListView;
    @FXML private Label headerText;
    @FXML private javafx.scene.layout.VBox filterContainer;
    @FXML private Button createArticleBtn;

    /**
     * Initializes the controller.
     * Sets up the custom CellFactory to render tags as clickable 'pills' as per the lo-fi prototypes
     * and handles the toggle logic so the user can select multiple filter tags
     */

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {

        kbService = KnowledgeBaseService.getInstance();

        allArticles = kbService.getArticles().get();
        List<Tag> allTags = kbService.getAllTags().get();

        List<String> tagNames = new  ArrayList<>();
        for (Tag tag : allTags) {
            tagNames.add(tag.getName());
        }

        tagListView.getItems().addAll(tagNames);

        updateArticleList();

        //setupDummyData();

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());

        tagListView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(String tagName, boolean empty) {
                super.updateItem(tagName, empty);

                if (empty || tagName == null) {
                    setText(null);
                    setStyle(null);
                } else {
                    setText(tagName);

                    boolean isActive = selectedTags.contains(tagName);

                    if (isActive) {
                        setStyle("-fx-background-color: #00897b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
                    }
                }
            }
        });

        tagListView.setOnMouseClicked(event -> {
            String clickedTag = tagListView.getSelectionModel().getSelectedItem();

            if (clickedTag != null) {
                if (selectedTags.contains(clickedTag)) {
                    selectedTags.remove(clickedTag);
                } else {
                    selectedTags.add(clickedTag);
                }

                tagListView.getSelectionModel().clearSelection();

                tagListView.refresh();

                updateArticleList();
            }
        });

        articleListView.setOnMouseClicked(event -> {
            String selectedTitle = articleListView.getSelectionModel().getSelectedItem();
            if (selectedTitle != null) {
                String realTitle = selectedTitle.replace(" (DRAFT)", "");
                Article selectedArticle = allArticles.stream()
                        .filter(a -> a.getTitle().equals(realTitle))
                        .findFirst()
                        .orElse(null);

                if (selectedArticle != null) {
                    try {
                        openArticleView(selectedArticle);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });

        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = (currentUser != null && currentUser.isAdmin());
        createArticleBtn.setVisible(isAdmin);
        createArticleBtn.setManaged(isAdmin);

        SearchState.getInstance().searchQueryProperty().addListener((obs, oldVal, newVal) -> {
            updateArticleList();
        });

    }

    /**
     * Filters the displayed articles based on the currently selected tags.
     * If no tags are selected, show all. If tags are selected,
     * show articles that match any of the active tags.
     */

    private void updateArticleList() {
        filteredArticleTitles.clear();
        com.group32.sexual_health_app.models.User currentUser = com.group32.sexual_health_app.utils.UserSession.getInstance().getUser();
        boolean isAdmin = (currentUser != null && currentUser.isAdmin());

        String currentQuery = SearchState.getInstance().getSearchQuery();

        if (selectedTags.isEmpty() && (currentQuery == null || currentQuery.isEmpty())) {
            headerText.setText("All Articles");
        } else {
            headerText.setText("Filtered Results");
        }

        for (Article article : allArticles) {
            if (article.isDraft() && !isAdmin) {
                continue;
            }

            // 1. Check Fuzzy Search
            boolean matchesSearch = FuzzySearch.isMatch(currentQuery, article.getTitle());

            // 2. Check Tags
            boolean matchesTags = true;
            if (!selectedTags.isEmpty()) {
                matchesTags = false;
                for (Tag tag : article.getTags()) {
                    if (selectedTags.contains(tag.getName())) {
                        matchesTags = true;
                        break;
                    }
                }
            }

            // Add if both conditions are met
            if (matchesSearch && matchesTags) {
                String displayTitle = article.getTitle();
                if (article.isDraft()) {
                    displayTitle += " (DRAFT)";
                }
                filteredArticleTitles.add(displayTitle);
            }
        }
        filteredArticleTitles.sort(null);
        articleListView.setItems(filteredArticleTitles);
    }

    @FXML
    protected void onFilterButtonClick() {
        filterContainer.setVisible(!filterContainer.isVisible());
    }

    private void setupDummyData() {
        Tag stiTestTag = new Tag("STI Testing");
        Tag contraceptionTag = new Tag("Contraception");
        Tag heteroTag = new Tag("Heterosexual");
        Tag clinicInfoTag = new Tag("Clinic Information");

        Article a1 = new Article( "How to get tested", "Dr. Geronimo Cookies", "Navigate to the testing hub...", "/com/group32/sexual_health_app/images/blog-image_obgyn_how-are-stis-tested.png", false);
        a1.addTag(stiTestTag);
        a1.addTag(clinicInfoTag);

        Article a2 = new Article( "Types of Contraception", "Dr. Jace Meteor", "Lorem ipsum dolor sit amet, consectetur adipiscing elit," +
                " sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat." +
                " Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia " +
                "deserunt mollit anim id est laborum. Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim " +
                "veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat " +
                "nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.", null, false);
        a2.addTag(contraceptionTag);

        allArticles.addAll(java.util.Arrays.asList(a1, a2));
        tagListView.getItems().addAll("STI Testing", "Contraception", "Heterosexual", "Clinic Information");

        updateArticleList();
    }

    /**
     * Navigates to the article view.
     * Loads the new FXML and passes the selected article object to the ArticleViewController controller.
     */

    private void openArticleView(Article article) throws IOException {
        if (article.isDraft()) {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/editor-view.fxml"));
            javafx.scene.Parent root = loader.load();

            EditorViewController controller = loader.getController();
            controller.setDraft(article);

            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) articleListView.getScene().getWindow();
            stage.setScene(scene);
        }
        else {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/article-view.fxml"));
            javafx.scene.Parent root = loader.load();

            ArticleViewController controller = loader.getController();
            controller.setArticleData(article);

            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) articleListView.getScene().getWindow();
            stage.setScene(scene);
        }
    }

    @FXML
    public void onCreateArticleClicked() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("editor-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) createArticleBtn.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}