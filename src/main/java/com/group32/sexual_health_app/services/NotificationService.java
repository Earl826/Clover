package com.group32.sexual_health_app.services;

import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Notification;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

public class NotificationService extends BaseService {

    private static NotificationService instance;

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
}