package com.group32.sexual_health_app.services;

import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Notification;
import com.group32.sexual_health_app.utils.UserSession;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import javafx.application.Platform;
import javafx.geometry.Pos;

import org.controlsfx.control.Notifications;

public class NotificationService extends BaseService {

    private static NotificationService instance;

    private final List<Integer> seenNotificationIds = new ArrayList<>();

    public static NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    private NotificationService() {}

    public CompletableFuture<List<Notification>> getNotificationsForUser(UUID userId) {
        HttpRequest request = getBaseRequest("/notification?user_id=eq." + userId + "&order=date.desc")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        Notification[] notificationsArray = gson.fromJson(response.body(), Notification[].class);
                        return Arrays.asList(notificationsArray);
                    }
                    return new ArrayList<>();
                });
    }
    public CompletableFuture<List<Notification>> getAllNotifications() {

        UserSession session = UserSession.getInstance();
        if (session == null || session.getUser() == null || session.getUser().isGuest()) {
            LOGGER.info("User is not logged in");
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        UUID user_id = session.getUser().getUserId();

        HttpRequest request = getBaseRequest(
                "/notification?select=*&user_id=eq." + user_id + "&order=date.asc"
        ).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {

                    if (response.statusCode() != 200) {
                        LOGGER.warning("Failed to retrieve notifications: " + response.statusCode());
                        return new ArrayList<Notification>();
                    }

                    Notification[] notificationArray =
                            gson.fromJson(response.body(), Notification[].class);

                    List<Notification> result =
                            new ArrayList<>(Arrays.asList(notificationArray));

                    for (Notification n : result) {
                        if (!seenNotificationIds.contains(n.getNotificationId())) {
                            seenNotificationIds.add(n.getNotificationId());
                            showPopup(n.getTitle(), n.getBody());
                        }
                    }

                    return result;
                })
                .exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new ArrayList<Notification>();
                });
    }
//    public CompletableFuture<List<Notification>> getAllNotifications() {
//
//        UserSession session = UserSession.getInstance();
//        if (session == null || session.getUser() == null || session.getUser().isGuest()) {
//            LOGGER.info("User is not logged in");
//            return CompletableFuture.completedFuture(new ArrayList<>());
//        }
//
//        UUID user_id = session.getUser().getUserId();
//
//        HttpRequest request = getBaseRequest("/notification?select=*&user_id=eq." + user_id + "&order=date.asc").GET().build();
//        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
//                .thenApply(response -> {
//                    if (response.statusCode() == 200) {
//                        Notification[] notificationArray = gson.fromJson(response.body(), Notification[].class);
//                        LOGGER.info("Retrieved notifications from DB: " + notificationArray.length);
//                        return Arrays.asList(notificationArray);
//                    }
//                    LOGGER.warning("Failed to retrieve notifications from DB: " + response.statusCode());
//                    return new ArrayList<Notification>();
//                }).exceptionally(ex -> {
//                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
//                    return new ArrayList<>();
//                });
//    }


    public CompletableFuture<Void> markAllAsRead(UUID userId) {
        JsonObject body = new JsonObject();
        body.addProperty("is_read", true);

        HttpRequest request = getBaseRequest("/notification?user_id=eq." + userId)
                .method("PATCH", HttpRequest.BodyPublishers.ofString(body.toString()))
                .header("Content-Type", "application/json")
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200 && response.statusCode() != 204) {
                        LOGGER.warning("Failed to mark notifications as read: " + response.body());
                    }
                });
    }

    public CompletableFuture<Void> clearAllForUser(UUID userId) {
        HttpRequest request = getBaseRequest("/notification?user_id=eq." + userId)
                .DELETE()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() != 200 && response.statusCode() != 204) {
                        LOGGER.warning("Failed to clear notifications: " + response.body());
                    }
                });
    }


    private void showPopup(String title, String message) {
        Platform.runLater(() -> {
            Notifications.create()
                    .title(title)
                    .text(message)
                    .position(Pos.TOP_RIGHT)
                    .showInformation();
        });
    }
}