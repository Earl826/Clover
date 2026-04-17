package com.group32.sexual_health_app.models;

import com.group32.sexual_health_app.SexualHealthApp;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import com.group32.sexual_health_app.utils.ThemeManager;


import java.io.IOException;

public class NavigationBar extends HBox {
    private Button home;
    private Button kBase;
    private Button notifs;
    private Button testHub;
    private final double buttonSize = 30;

    public NavigationBar() {
        home = new Button();
        kBase = new Button();
        notifs = new Button();
        testHub = new Button();
        getChildren().addAll(home, kBase, notifs, testHub);

        home.setOnAction(e -> goToHome());
        kBase.setOnAction(e -> goToKBase());
        notifs.setOnAction(e -> goToNotifs());
        testHub.setOnAction(e -> goToTestHub());

        //Image homeIcon = new Image(getClass().getResourceAsStream("/com/group32/sexual_health_app/images/home.png"),
        //        30, 30, false, false);
        //home.setGraphic(new ImageView(homeIcon));

        BackgroundImage homeIcon = bgIcon("/com/group32/sexual_health_app/images/home.png");
        home.setBackground(new Background(homeIcon));
        home.setPrefSize(buttonSize, buttonSize);
        home.getStyleClass().add("nav-button");
        BackgroundImage bookIcon = bgIcon("/com/group32/sexual_health_app/images/book.png");
        kBase.setBackground(new Background(bookIcon));
        kBase.setPrefSize(buttonSize, buttonSize);
        kBase.getStyleClass().add("nav-button");
        BackgroundImage bellIcon = bgIcon("/com/group32/sexual_health_app/images/bell.png");
        notifs.setBackground(new Background(bellIcon));
        notifs.setPrefSize(buttonSize, buttonSize);
        notifs.getStyleClass().add("nav-button");
        BackgroundImage flaskIcon = bgIcon("/com/group32/sexual_health_app/images/flask.png");
        testHub.setBackground(new Background(flaskIcon));
        testHub.setPrefSize(buttonSize, buttonSize);
        testHub.getStyleClass().add("nav-button");

        setAlignment(Pos.BOTTOM_CENTER);
        setSpacing(50);
        this.getStyleClass().add("nav-bar");
    }

    private BackgroundImage bgIcon(String resource)
    {
        BackgroundSize size = new BackgroundSize(
                50,
                50,
                true,
                true,
                true,
                false);
        BackgroundImage icon = new BackgroundImage(new Image(getClass().getResourceAsStream(resource)),
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                size);
        return icon;
    }

    private void goToHome() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("welcome-page-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) kBase.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void goToKBase() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("knowledge-base-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) kBase.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void goToNotifs() {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("notifications-view.fxml"));
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) notifs.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

//    private void goToSettings() {
//        try {
//            FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("settings-view.fxml"));
//            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
//            ((Stage) notifs.getScene().getWindow()).setScene(scene);
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }

    private void goToTestHub() {
        User currentUser = UserSession.getInstance().getUser();
        boolean isAdmin = (currentUser != null && currentUser.isAdmin());

        if (currentUser == null || currentUser.isGuest()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Access Denied");
            alert.setHeaderText(null);
            alert.setContentText("Please login or register to access the Testing Hub.");
            alert.showAndWait();

            return;
        }

        try {
            FXMLLoader fxmlLoader;
            if (isAdmin) {
                fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-testhub-view.fxml"));
            } else {
                fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("user-testhub-view.fxml"));
            }
            Scene scene = new Scene(fxmlLoader.load(), 335, 720);
            ThemeManager.applyTheme(scene);
            ((Stage) notifs.getScene().getWindow()).setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
