package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.Notification;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.utils.UserSession;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class NotificationService extends BaseService {

    private static NotificationService instance;

    private NotificationService() {
    }

    public static NotificationService getInstance() {
        if (instance == null) {
            instance = new NotificationService();
        }
        return instance;
    }

    public CompletableFuture<List<Notification>> getAllNotifications() {

        UserSession  session = UserSession.getInstance();
        if (session == null || session.getUser() == null || session.getUser().isGuest()) {
            LOGGER.info("User is not logged in");
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        UUID user_id = session.getUser().getUserId();

        HttpRequest request = getBaseRequest("/notification?select=*&user_id=eq." + user_id).GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        Notification[] notificationArray = gson.fromJson(response.body(), Notification[].class);
                        LOGGER.info("Retrieved notifications from DB: " + notificationArray.length);
                        return Arrays.asList(notificationArray);
                    }
                    LOGGER.warning("Failed to retrieve notifications from DB: " + response.statusCode());
                    return new ArrayList<Notification>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new ArrayList<>();
                });
    }



}
