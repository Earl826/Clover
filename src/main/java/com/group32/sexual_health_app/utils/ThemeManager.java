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

                String baseCss = ThemeManager.class.getResource("/css/base-styles.css").toExternalForm();
                if (baseCss != null) scene.getStylesheets().add(baseCss);

                if (settings.isHighContrastEnabled()) {
                    String hcCss = ThemeManager.class.getResource("/css/high-contrast.css").toExternalForm();
                    if (hcCss != null) scene.getStylesheets().add(hcCss);
                }

                String currentFontSize = settings.getFontSize();
                if (currentFontSize == null) {
                    currentFontSize = "Default";
                }

                String fontCss = switch (currentFontSize) {
                    case "Large" -> "/css/font-large.css";
                    case "Extra Large" -> "/css/font-xlarge.css";
                    default -> null;
                };

                if (fontCss != null) {
                    String fontResource = ThemeManager.class.getResource(fontCss).toExternalForm();
                    if (fontResource != null) scene.getStylesheets().add(fontResource);
                }
            });
        });
    }
}

