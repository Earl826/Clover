package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.ExecutionException;

import static java.util.Collections.list;

public class EditorViewController {
    private Integer id;
    private String author;
    private StringProperty title;
    private StringProperty body;
    public KnowledgeBaseService kbService;
    private List<Tag> allTags;
    private Dictionary<String, Label> tagLabels;
    private Set<Label> selectedTags = new HashSet<>();

    @FXML private TilePane tagListView;
    @FXML private javafx.scene.layout.VBox filterContainer;
    @FXML private TextField titleField;
    @FXML private TextArea bodyField;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        tagLabels = new Hashtable<>();
        kbService = KnowledgeBaseService.getInstance();

        allTags = kbService.getAllTags().get();

        for (Tag tag : allTags) {
            addTileNode(tag.getName());
        }
        tagListView.setTileAlignment(Pos.CENTER_LEFT);

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());

        title = new SimpleStringProperty();
        title.bind(titleField.textProperty());
        body = new SimpleStringProperty();
        body.bind(bodyField.textProperty());

        User currentUser = UserSession.getInstance().getUser();
        author = currentUser.getFullName();
    }

    public void setDraft(Article a) {
        titleField.setText(a.getTitle());
        bodyField.setText(a.getBody());
        for (Tag tag : a.getTags()) {
            selectLabel(tagLabels.get(tag.getName()));
        }
        author = a.getAuthor();
        id = a.getID();
    }

    private void addTileNode(String text) {
        Label l = new Label(text);
        tagLabels.put(text, l);
        l.setPrefHeight(50);
        l.setMinWidth(75);

        l.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
        l.setAlignment(Pos.CENTER);

        l.setOnMouseClicked(e -> {
            if (!selectedTags.contains(l)) {
                selectLabel(l);
                //doSomething();
            } else {
                clearSelection(l);
            }
        });
        tagListView.getChildren().add(l);
    }

    private void selectLabel(Label label) {
        label.setStyle("-fx-background-color: #00897b; -fx-text-fill: white; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2; -fx-font-weight: bold;");
        selectedTags.add(label);
    }

    private void clearSelection(Label label) {
        if (label != null){
            label.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
            selectedTags.remove(label);
        }
    }

    @FXML
    public void onFilterButtonClick(ActionEvent actionEvent) { filterContainer.setVisible(!filterContainer.isVisible()); }

    @FXML
    public void onSaveDraftButtonClick(ActionEvent actionEvent) {
        Article article;
        if (id != null) {
            article = new Article(id, title.getValue(), author, body.getValue(), "", true);
        } else {
            article = new Article(title.getValue(), author, body.getValue(), "", true);
        }
        for (Tag tag : allTags) {
            article.addTag(tag);
        }
        kbService.upsertArticle(article);

        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(new Scene(fxmlLoader.load(), 335, 720));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onPublishButtonClick(ActionEvent actionEvent) {
        Article article;
        if (id != null) {
            article = new Article(id, title.getValue(), author, body.getValue(), "", false);
        } else {
            article = new Article(title.getValue(), author, body.getValue(), "", false);
        }
        for (Tag tag : allTags) {
            article.addTag(tag);
        }
        kbService.upsertArticle(article);

        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(new Scene(fxmlLoader.load(), 335, 720));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onBackClicked(){
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Stage stage = (Stage) titleField.getScene().getWindow();
            stage.setScene(new Scene(fxmlLoader.load(), 335, 720));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
