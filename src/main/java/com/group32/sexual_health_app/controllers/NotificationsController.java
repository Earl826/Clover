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

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

public class NotificationsController {

    @FXML private ListView<String> notificationsListView;
    @FXML private Label emptyLabel;

    private final ObservableList<String> items = FXCollections.observableArrayList();
    private SettingsService settingsService;
    private NotificationService notificationService;

    @FXML
    public void initialize() {
        settingsService = SettingsService.getInstance();
        notificationService = NotificationService.getInstance();
        notificationsListView.setItems(items);

        loadNotifications();
    }

    private void loadNotifications() {
        try {
            Settings s = settingsService.getSettings().get();
            items.clear();

            if (!s.isNotificationsEnabled()) {
                emptyLabel.setText("Notifications are turned off in Settings.");
                return;
            }

            User currentUser = UserSession.getInstance().getUser();
            NotificationService notificationService = NotificationService.getInstance();

            if (currentUser == null) {
                emptyLabel.setText("No user logged in.");
                return;
            }

            emptyLabel.setText("");

            // Demo Notifs

            if (currentUser.isGuest()) {

                items.add(formatNotif(
                        "Guest Mode",
                        "You are using the app as a guest. Some features may be limited.",
                        LocalDateTime.now().minusMinutes(10)
                ));

            } else {

                items.add(formatNotif(
                        "Welcome " + currentUser.getFullName(),
                        "Thanks for logging in to the Sexual Health App.",
                        LocalDateTime.now().minusMinutes(5)
                ));

                items.add(formatNotif(
                        "Reminder",
                        "Don't forget to check the Knowledge Base for health information.",
                        LocalDateTime.now().minusHours(2)
                ));

                items.add(formatNotif(
                        "Privacy",
                        "You can review your privacy settings in the Settings page.",
                        LocalDateTime.now().minusDays(1)
                ));

                List<Notification> notifications = notificationService.getAllNotifications().get();

                for (Notification notification : notifications) {
                    items.add(formatNotif(
                            notification.getTitle(),
                            notification.getBody(),
                            notification.getDate()
                    ));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            emptyLabel.setText("Could not load notifications.");
        }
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

            items.clear();
            emptyLabel.setText("No notifications.");
        } catch (Exception e) {
            e.printStackTrace();
            emptyLabel.setText("Could not clear notifications.");
        }

    }

}