package com.group32.sexual_health_app.models;

import com.google.gson.annotations.SerializedName;

import java.time.LocalDateTime;

public class Notification {

    @SerializedName("notification_id")
    private Integer notificationId;
    private String title;
    private String body;
    private LocalDateTime date;
    private boolean read;

    public Notification(String title, String body, LocalDateTime date, boolean read) {
        this.title = title;
        this.body = body;
        this.date = date;
        this.read = read;
    }

    public void read () {
        read = true;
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
        return read;
    }


}
