package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

import java.time.LocalDateTime;
import java.util.UUID;

public class Notification {

    @SerializedName("notification_id")
    private UUID notificationId;

    @SerializedName("user_id")
    private UUID userId;

    private String title;
    private String body;
    private LocalDateTime date;

    @SerializedName("is_read")
    private Boolean isRead;

    public Notification() {
    }

    public Notification(String title, String body, LocalDateTime date, boolean isRead) {
        this.title = title;
        this.body = body;
        this.date = date;
        this.isRead = isRead;
    }

    public UUID getNotificationId() {
        return notificationId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getBody() {
        return body;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean isRead() {
        return isRead != null && isRead;
    }

    public void read() {
        this.isRead = true;
    }
}
