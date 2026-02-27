package components;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.utils.SearchState;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;

public class SearchBar extends HBox {

    public SearchBar() {
        this.setAlignment(Pos.CENTER_LEFT);
        this.setSpacing(10.0);

        TextField searchField = new TextField();
        searchField.setPromptText("Search...");
        searchField.setStyle("-fx-background-radius: 15; -fx-background-color: #f0f0f0;");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchField.setText(SearchState.getInstance().getSearchQuery());

        Label iconLabel = new Label("!");
        iconLabel.setTextFill(Color.BLACK);
        iconLabel.setFont(Font.font("System", FontWeight.BOLD, 24.0));

        iconLabel.setOnMouseClicked(event -> {
            Platform.exit();
            System.exit(0);
        });

        this.getChildren().addAll(searchField, iconLabel);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            SearchState.getInstance().setSearchQuery(newValue);
        });

        searchField.setOnAction(event -> {
            if (!isKnowledgeBaseActive()) {
                redirectToKnowledgeBase();
            }
        });

        Platform.runLater(() -> {
            if (this.getScene() != null && this.getScene().getRoot() != null) {
                this.getScene().getRoot().requestFocus();
            }
        });
    }

    private boolean isKnowledgeBaseActive() {
        Stage stage = (Stage) this.getScene().getWindow();
        return stage != null && "Knowledge Base".equals(stage.getTitle());
    }

    private void redirectToKnowledgeBase() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            Stage stage = (Stage) this.getScene().getWindow();
            stage.setTitle("Knowledge Base");
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
