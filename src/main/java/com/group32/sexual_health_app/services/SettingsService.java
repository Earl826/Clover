package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import com.group32.sexual_health_app.models.Settings;
import com.group32.sexual_health_app.utils.UserSession;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.concurrent.CompletableFuture;

public class SettingsService {

    private static SettingsService instance;

    public static SettingsService getInstance() {
        if (instance == null) {
            instance = new SettingsService();
        }
        return instance;
    }

    private SettingsService() {
        try {
            System.out.println(getSettings().get());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    Gson gson = new Gson();


    private Path getSettingsPath() {
        String fileName = "settings_default.json";
        UserSession session = UserSession.getInstance();

        if (session != null && session.getUser() != null && !session.getUser().isGuest()) {
            fileName = "settings_" + session.getUser().getUserId().toString() + ".json";
        }
        return Paths.get(System.getProperty("user.home"), ".sexual_health_app", fileName);
    }

    public CompletableFuture<Settings> getSettings() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                ensureFileExists();

                String json = Files.readString(getSettingsPath(), StandardCharsets.UTF_8).trim();
                if (json.isEmpty()) {
                    Settings defaults = new Settings();
                    saveSettingsSync(defaults);
                    return defaults;
                }

                Settings loaded = gson.fromJson(json, Settings.class);
                return (loaded == null) ? new Settings() : loaded;

            } catch (Exception e) {
                e.printStackTrace();
                return new Settings();
            }
        });
    }

    public CompletableFuture<Void> saveSettings(Settings settings) {
        return CompletableFuture.runAsync(() -> {
            try {
                saveSettingsSync(settings);
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    public CompletableFuture<Settings> resetToDefaults() {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Settings defaults = new Settings();
                saveSettingsSync(defaults);
                return defaults;
            } catch (Exception e) {
                e.printStackTrace();
                return new Settings();
            }
        });
    }


    private void ensureFileExists() throws IOException {
        if (Files.notExists(getSettingsPath().getParent())) {
            Files.createDirectories(getSettingsPath().getParent());
        }
        if (Files.notExists(getSettingsPath())) {
            Files.writeString(getSettingsPath(), "", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        }
    }

    private void saveSettingsSync(Settings settings) throws IOException {
        ensureFileExists();
        String json = gson.toJson(settings);
        Files.writeString(getSettingsPath(), json, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

}