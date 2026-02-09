package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.services.KnowledgeBaseService;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.OverrunStyle;
import javafx.scene.layout.TilePane;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

public class EditorViewController {
    private Article article;
    public KnowledgeBaseService kbService;
    private Set<Label> selectedTags = new HashSet<>();

    @FXML private TilePane tagListView;
    @FXML private javafx.scene.layout.VBox filterContainer;

    @FXML
    public void initialize() throws ExecutionException, InterruptedException {
        kbService = KnowledgeBaseService.getInstance();

        List<Tag> allTags = kbService.getAllTags().get();

        for (Tag tag : allTags) {
            addTileNode(tag.getName());
        }

        filterContainer.managedProperty().bind(filterContainer.visibleProperty());
    }

    private void addTileNode(String text) {
        Label l = new Label(text);
        l.setPrefHeight(50);

        l.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
        l.setAlignment(Pos.CENTER);

        l.setOnMouseClicked(e -> {
            if (!selectedTags.contains(l)) {
                if (!e.isControlDown()) {
                    clearSelection();
                }
                selectLabel(l);
                //doSomething();
            } else {
                if (e.isControlDown()) {
                    clearSelection(l);
                } else {
                    clearSelection();
                }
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

    private void clearSelection() {

        for (Label l : selectedTags) {
            l.setStyle("-fx-background-color: #f0f0f0; -fx-text-fill: black; -fx-background-radius: 20; -fx-padding: 5 10; -fx-background-insets: 2;");
        }

        selectedTags.clear();
    }

    //public void init(String currentUser)
    //{
    //    article = new Article("", currentUser, "", "");
    //}
    //public void init(Article toEdit) { article = toEdit; }

    public void onFilterButtonClick(ActionEvent actionEvent) { filterContainer.setVisible(!filterContainer.isVisible()); }
}
