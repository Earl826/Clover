package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.Notification;
import com.group32.sexual_health_app.models.Settings;
import com.group32.sexual_health_app.services.NotificationService;
import com.group32.sexual_health_app.services.SettingsService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.lang.reflect.Array;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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

            emptyLabel.setText("");

//            items.add(formatNotif("Reminder", "Hello!!!!", LocalDateTime.now()));
//            items.add(formatNotif("Testing", "Consider booking a routine test this month.", LocalDateTime.now().minusDays(1)));

            List<Notification> notifications = notificationService.getAllNotifications().get();

            for  (Notification notification : notifications) {
                String newTitle = notification.getTitle();
                if (notification.isRead())
                {
                    newTitle = "[Read] " + newTitle;
                }
                items.add(formatNotif(newTitle, notification.getBody(), notification.getDate()));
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
        for (int i = 0; i < items.size(); i++) {
            String s = items.get(i);
            if (!s.startsWith("[Read] ")) {
                items.set(i, "[Read] " + s);
            }
        }
    }

    @FXML
    private void onClearAll() {
        items.clear();
        emptyLabel.setText("No notifications.");
    }
}