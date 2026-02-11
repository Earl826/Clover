package com.group32.sexual_health_app.models;

public class Settings {
    private boolean notificationsEnabled;
    private int reminderHour;
    private int reminderMinute;
    private boolean hideSensitiveNotifs;

    private boolean appLockEnabled;
    private String pin;

    public Settings() {
        this.notificationsEnabled = true;
        this.reminderHour = 9;
        this.reminderMinute = 0;
        this.hideSensitiveNotifs = true;

        this.appLockEnabled = false;
        this.pin = "";
    }


    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

}