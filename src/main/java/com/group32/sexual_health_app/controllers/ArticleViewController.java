package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.TestKitService;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

public class ArticleViewController {
    @FXML private Label titleLabel;
    @FXML private Label authorLabel;
    @FXML private Label bodyLabel;
    @FXML private ImageView articleImage;
    @FXML private Button testKitButton;

    /**
     * Receives the Article object from the previous screen (KnowledgeBaseController)
     * and adds the UI labels and image.
     */

    public void setArticleData(Article article) {
        titleLabel.setText(article.getTitle());
        authorLabel.setText("By " + article.getAuthor());
        bodyLabel.setText(article.getBody());
        Integer linkedTest = article.getTestKit();
        System.out.println(linkedTest);
        if (linkedTest == null) {
            testKitButton.setVisible(false);
        }
        else {
            TestKitService.getInstance().getTestKits().thenAccept(kits -> {
                for (TestingKit kit : kits) {
                    System.out.println(kit.getID());
                    if (Objects.equals(kit.getID(), linkedTest)) {
                        testKitButton.setText("Order " + kit.getTestType());
                    }
                }
            });
        }

        if (article.getImagePath() != null && !article.getImagePath().isEmpty()) {
            try {
                String path = article.getImagePath();
                if (path.startsWith("http")) {
                    articleImage.setImage(new Image(path, true));
                } else {
                    articleImage.setImage(new Image(getClass().getResourceAsStream(path)));
                }
                articleImage.setVisible(true);
                articleImage.setManaged(true);
            } catch(Exception e) {
                System.out.println("Could not load image: " + article.getImagePath());
            }
        } else {
            articleImage.setVisible(false);
            articleImage.setManaged(false);
        }
    }

    @FXML
    public void onBackClicked(){
        try{
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
