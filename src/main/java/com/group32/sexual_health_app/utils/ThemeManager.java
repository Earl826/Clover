package com.group32.sexual_health_app.utils;

import com.group32.sexual_health_app.services.SettingsService;
import javafx.application.Platform;
import javafx.scene.Scene;

public class ThemeManager {
    public static void applyTheme(Scene scene) {
        if (scene == null) return;

        SettingsService.getInstance().getSettings().thenAccept(settings -> {
            Platform.runLater(() -> {
                scene.getStylesheets().clear();

                scene.getStylesheets().add(ThemeManager.class.getResource("/css/base-styles.css").toExternalForm());

                if (settings.isHighContrastEnabled()) {
                    scene.getStylesheets().add(ThemeManager.class.getResource("/css/high-contrast.css").toExternalForm());
                }

                String fontCss = switch (settings.getFontSize()) {
                    case "Large" -> "/css/font-large.css";
                    case "Extra Large" -> "/css/font-xlarge.css";
                    default -> "";
                };

                if (!fontCss.isEmpty()) {
                    scene.getStylesheets().add(ThemeManager.class.getResource(fontCss).toExternalForm());
                }
            });
        });
    }
}
