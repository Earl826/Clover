package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.TestKitService;
import com.group32.sexual_health_app.utils.ThemeManager;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.Objects;

public class ArticleViewController {
    @FXML private Label titleLabel;
    @FXML private Label authorLabel;
    @FXML private Label bodyLabel;
    @FXML private ImageView articleImage;
    @FXML private Button testKitButton;
    private TestingKit linkedTest;

    /**
     * Receives the Article object from the previous screen (KnowledgeBaseController)
     * and adds the UI labels and image.
     */

    public void setArticleData(Article article) {
        titleLabel.setText(article.getTitle());
        authorLabel.setText("By " + article.getAuthor());
        bodyLabel.setText(article.getBody());
        Integer linkedTestID = article.getTestKit();
        if (linkedTestID == null) {
            testKitButton.setVisible(false);
            testKitButton.setDisable(true);
        }
        else {
            TestKitService.getInstance().getTestKits().thenAccept(kits -> {
                Platform.runLater(() -> {
                    for (TestingKit kit : kits) {
                        if (Objects.equals(kit.getID(), linkedTestID)) {
                            testKitButton.setText("Order " + kit.getTestType());
                            linkedTest = kit;
                        }
                    }
                });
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

    @FXML
    public void onTestKitClicked() {
        User currentUser = UserSession.getInstance().getUser();
        if (currentUser == null || currentUser.isGuest()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Denied");
            alert.setHeaderText(null);
            alert.setContentText("Please login or register to access the Testing Hub.");
            alert.showAndWait();
            return;
        }
        else if (currentUser != null && currentUser.isAdmin()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Denied");
            alert.setHeaderText(null);
            alert.setContentText("Please login as patient to order testing kits.");
            alert.showAndWait();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/group32/sexual_health_app/order-kit-view.fxml"));
            javafx.scene.Parent root = loader.load();

            OrderKitController controller = loader.getController();
            controller.setCurrentlySelectedKit(linkedTest);

            Scene scene = new Scene(root, 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) titleLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
