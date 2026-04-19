package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutionException;

public class EditorViewController {
    private Integer id;
    private String author;
    private StringProperty title = new SimpleStringProperty();
    private StringProperty body = new SimpleStringProperty();
    private BooleanProperty hasId = new SimpleBooleanProperty();;
    public KnowledgeBaseService kbService;
    private Dictionary<String, Label> tagToLabel = new Hashtable<>();
    private Dictionary<Label, Tag> labelToTag = new Hashtable<>();
    private Set<Tag> selectedTags = new HashSet<>();
    private Set<Label> selectedLabels = new HashSet<>();
    private File selectedImageFile = null;
    private String currentImagePath = "";

    @FXML private TilePane tagListView;
    @FXML private javafx.scene.layout.VBox filterContainer;
    @FXML private TextField titleField;
    @FXML private TextArea bodyField;
    @FXML private Button deleteButton;
    @FXML private Label imageNameLabel;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        kbService = KnowledgeBaseService.getInstance();

        List <Tag> allTags = kbService.getAllTags().get();

        for (Tag tag : allTags) {
            addTileNode(tag);
        }
        tagListView.setTileAlignment(Pos.CENTER_LEFT);

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());

        title.bind(titleField.textProperty());
        body.bind(bodyField.textProperty());
        hasId.set(false);
        deleteButton.disableProperty().bind(hasId.not());

        User currentUser = UserSession.getInstance().getUser();
        author = currentUser.getFullName();
    }

    public void setDraft(Article a) {
        titleField.setText(a.getTitle());
        bodyField.setText(a.getBody());
        for (Tag tag : a.getTags()) {
            selectLabel(tagToLabel.get(tag.getName()));
        }
        author = a.getAuthor();
        id = a.getID();
        hasId.set(true);
        currentImagePath = a.getImagePath() != null ? a.getImagePath() : "";
    }

    private void addTileNode(Tag tag) {
        String text = tag.getName();
        Label l = new Label(text);
        tagToLabel.put(text, l);
        labelToTag.put(l, tag);
        l.setPrefHeight(50);
        l.setMinWidth(75);

        l.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 5; -fx-background-insets: 2;");
        l.setAlignment(Pos.CENTER);

        l.setOnMouseClicked(e -> {
            if (!selectedLabels.contains(l)) {
                selectLabel(l);
            } else {
                clearSelection(l);
            }
        });
        tagListView.getChildren().add(l);
    }

    private void selectLabel(Label label) {
        label.setStyle("-fx-background-color: #00897b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2; -fx-font-weight: bold;");
        selectedLabels.add(label);
        selectedTags.add(labelToTag.get(label));
    }

    private void clearSelection(Label label) {
        if (label != null){
            label.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
            selectedLabels.remove(label);
            selectedTags.remove(labelToTag.get(label));
        }
    }

    @FXML
    public void onFilterButtonClick(ActionEvent actionEvent) { filterContainer.setVisible(!filterContainer.isVisible()); }

    @FXML
    public void onDeleteButtonClick(ActionEvent actionEvent) {
        kbService.deleteArticle(id);
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onSaveDraftButtonClick(ActionEvent actionEvent) {
        // Check if the user has uploaded a new image to use, if not then use the old one
        String finalImagePath = currentImagePath;
        if (selectedImageFile != null) {
            finalImagePath = kbService.uploadImage(selectedImageFile);
        }

        Article article;
        if (id != null) {
            article = new Article(id, title.getValue(), author, body.getValue(), finalImagePath, true, null);
        } else {
            article = new Article(title.getValue(), author, body.getValue(), finalImagePath, true, null);
        }
        for (Tag tag : selectedTags) {
            article.addTag(tag);
        }
        kbService.upsertArticle(article);

        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onPublishButtonClick(ActionEvent actionEvent) {
        // Check if the user has uploaded a new image to use, if not then use the old one
        String finalImagePath = currentImagePath;
        if (selectedImageFile != null) {
            finalImagePath = kbService.uploadImage(selectedImageFile);
        }

        Article article;
        if (id != null) {
            article = new Article(id, title.getValue(), author, body.getValue(), finalImagePath, false, null);
        } else {
            article = new Article(title.getValue(), author, body.getValue(), finalImagePath, false, null);
        }
        for (Tag tag : selectedTags) {
            article.addTag(tag);
        }
        kbService.upsertArticle(article);

        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onBackClicked(){
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onUploadImageClick(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Article Cover Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        Stage stage = (Stage) titleField.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            if (file.length() > 5242880) {
                Alert alert = new Alert(Alert.AlertType.ERROR, "File size is too large! Please select an image under 5MB.");
                alert.showAndWait();
                return;
            }
            selectedImageFile = file;
            imageNameLabel.setText(file.getName());
        }
    }
}
