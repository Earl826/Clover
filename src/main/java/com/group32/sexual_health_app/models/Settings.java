package com.group32.sexual_health_app.models;

public class Settings {
    private boolean notificationsEnabled;
    private int reminderHour;
    private int reminderMinute;
    private boolean hideSensitiveNotifs;

    private boolean appLockEnabled;
    private String pin;
    private boolean highContrastEnabled;
    private String fontSize;

    public Settings() {
        this.notificationsEnabled = true;
        this.reminderHour = 9;
        this.reminderMinute = 0;
        this.hideSensitiveNotifs = true;

        this.appLockEnabled = false;
        this.pin = "";

        this.highContrastEnabled = false;
        this.fontSize = "Default";
    }


    public boolean isNotificationsEnabled() { return notificationsEnabled; }
    public void setNotificationsEnabled(boolean notificationsEnabled) { this.notificationsEnabled = notificationsEnabled; }

    public boolean isHighContrastEnabled() { return highContrastEnabled; }
    public void setHighContrastEnabled(boolean highContrastEnabled) { this.highContrastEnabled = highContrastEnabled; }

    public String getFontSize() { return fontSize; }
    public void setFontSize(String fontSize) { this.fontSize = fontSize; }

}