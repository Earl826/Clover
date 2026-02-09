package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Article;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

public class EditorViewController {
    private Article article;
    @FXML private javafx.scene.layout.VBox filterContainer;

    public EditorViewController(String currentUser)
    {
        article = new Article("", currentUser, "", "");
    }
    public EditorViewController(Article toEdit) { article = toEdit; }

    public void onFilterButtonClick(ActionEvent actionEvent) { filterContainer.setVisible(!filterContainer.isVisible()); }
}
