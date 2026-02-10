package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.TilePane;

import java.util.*;
import java.util.concurrent.ExecutionException;

public class EditorViewController {
    private StringProperty title;
    private StringProperty body;
    public KnowledgeBaseService kbService;
    private Dictionary<String, Label> tagLabels;
    private Set<Label> selectedTags = new HashSet<>();

    @FXML private TilePane tagListView;
    @FXML private javafx.scene.layout.VBox filterContainer;
    @FXML private TextField titleField;
    @FXML private TextField bodyField;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        tagLabels = new Hashtable<>();
        kbService = KnowledgeBaseService.getInstance();

        List<Tag> allTags = kbService.getAllTags().get();

        for (Tag tag : allTags) {
            addTileNode(tag.getName());
        }
        tagListView.setTileAlignment(Pos.CENTER_LEFT);

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());

        title = new SimpleStringProperty();
        title.bind(titleField.textProperty());
        body = new SimpleStringProperty();
        body.bind(bodyField.textProperty());
    }

    public void setDraft(Article a) {
        titleField.setText(a.getTitle());
        bodyField.setText(a.getBody());
        for (Tag tag : a.getTags()) {
            selectLabel(tagLabels.get(tag.getName()));
        }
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

    public void onFilterButtonClick(ActionEvent actionEvent) { filterContainer.setVisible(!filterContainer.isVisible()); }

    public void onSaveDraftButtonClick(ActionEvent actionEvent) {
        Article article = new Article(title.getValue(), "hmm", body.getValue(), "");
        System.out.println(title.getValue());
    }
}
