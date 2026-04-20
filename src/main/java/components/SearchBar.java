package components;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.utils.SearchState;
import com.group32.sexual_health_app.utils.ThemeManager;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class SearchBar extends HBox {

    public SearchBar() {
        this.setAlignment(Pos.CENTER_LEFT);
        this.setSpacing(10.0);

        Image img = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/group32/sexual_health_app/images/settings.png")));
        ImageView settingsIcon = new ImageView(img);
        settingsIcon.setFitWidth(20);
        settingsIcon.setFitHeight(20);
        settingsIcon.setPreserveRatio(true);
        settingsIcon.getStyleClass().add("settings-icon");
        settingsIcon.setStyle("-fx-cursor: hand;");
        settingsIcon.setPickOnBounds(true);
        settingsIcon.setOnMouseClicked(event -> goToSettings());

        TextField searchField = new TextField();
        searchField.setPromptText("Search...");
        searchField.getStyleClass().add("search-bar-field");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        searchField.setText(SearchState.getInstance().getSearchQuery());

        Label iconLabel = new Label("!");
        iconLabel.getStyleClass().add("quick-exit-icon-label");
        iconLabel.setFont(Font.font("System", FontWeight.BOLD, 24.0));
        iconLabel.setStyle("-fx-cursor: hand;");

        iconLabel.setOnMouseClicked(event -> {
            Platform.exit();
            System.exit(0);
        });

        this.getChildren().addAll(settingsIcon, searchField, iconLabel);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            SearchState.getInstance().setSearchQuery(newValue);
        });

        searchField.setOnAction(event -> {
            if (!isKnowledgeBaseActive()) {
                redirectToSearchResults();
            }
        });

        Platform.runLater(() -> {
            if (this.getScene() != null && this.getScene().getRoot() != null) {
                this.getScene().getRoot().requestFocus();
            }
        });
    }

    private void goToSettings() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("settings-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) this.getScene().getWindow();
            stage.setTitle("Settings");
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean isKnowledgeBaseActive() {
        Stage stage = (Stage) this.getScene().getWindow();
        return stage != null && "Knowledge Base".equals(stage.getTitle());
    }

    private void redirectToSearchResults() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("search-results-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            Stage stage = (Stage) this.getScene().getWindow();
            stage.setTitle("Search Results");
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
