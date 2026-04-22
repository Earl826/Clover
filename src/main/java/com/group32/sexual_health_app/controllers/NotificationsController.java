package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Notification;
import com.group32.sexual_health_app.models.Settings;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.services.NotificationService;
import com.group32.sexual_health_app.services.SettingsService;
import com.group32.sexual_health_app.utils.UserSession;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

public class NotificationsController {

    @FXML private VBox notificationsListContainer;
    @FXML private Label emptyLabel;

    private SettingsService settingsService;
    private NotificationService notificationService;

    @FXML
    public void initialize() {
        settingsService = SettingsService.getInstance();
        notificationService = NotificationService.getInstance();
        loadNotifications();

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(5), e -> loadNotifications())
        );
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    private void loadNotifications() {
        try {
            Settings s = settingsService.getSettings().get();
            notificationsListContainer.getChildren().clear();

            if (!s.isNotificationsEnabled()) {
                emptyLabel.setText("Notifications are turned off in Settings.");
                return;
            }

            User currentUser = UserSession.getInstance().getUser();

            if (currentUser == null) {
                emptyLabel.setText("No user logged in.");
                return;
            }

            if (currentUser.isGuest()) {
                Label guestLabel = createNotificationLabel(formatNotif(
                        "Guest Mode",
                        "You are using the app as a guest. Some features may be limited.",
                        LocalDateTime.now().minusMinutes(10)
                ));
                notificationsListContainer.getChildren().add(guestLabel);
                emptyLabel.setText("");

            } else {

                List<Notification> notifications = notificationService.getAllNotifications().get();


                for (Notification notification : notifications) {
                    Label notifLabel = createNotificationLabel(formatNotif(
                            notification.getTitle(),
                            notification.getBody(),
                            notification.getDate()
                    ));
                    notificationsListContainer.getChildren().add(notifLabel);
                }

                if (notificationsListContainer.getChildren().isEmpty()) {
                    emptyLabel.setText("No notifications.");
                } else {
                    emptyLabel.setText("");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            emptyLabel.setText("Could not load notifications.");
        }
    }

    private Label createNotificationLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.getStyleClass().add("list-cell");
        label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle("-fx-padding: 10px;");
        return label;
    }

    private String formatNotif(String title, String message, LocalDateTime time) {
        String t = time.format(DateTimeFormatter.ofPattern("dd/MM/yyyy, HH:mm"));
        return title + " • " + t + "\n" + message;
    }


    @FXML
    private void onMarkAllRead() {
        try {
            User currentUser = UserSession.getInstance().getUser();

            if (currentUser != null) {
                notificationService.markAllAsRead(currentUser.getUserId()).get();
            }

            loadNotifications();
        } catch (Exception e) {
            e.printStackTrace();
            emptyLabel.setText("Could not mark notifications as read.");
        }
    }

    @FXML
    private void onClearAll() {
        try {
            User currentUser = UserSession.getInstance().getUser();

            if (currentUser != null) {
                notificationService.clearAllForUser(currentUser.getUserId()).get();
            }

            notificationsListContainer.getChildren().clear();
            emptyLabel.setText("No notifications.");
        } catch (Exception e) {
            e.printStackTrace();
            emptyLabel.setText("Could not clear notifications.");
        }

    }

}