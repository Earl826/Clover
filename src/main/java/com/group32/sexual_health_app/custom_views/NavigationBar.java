package com.group32.sexual_health_app.custom_views;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class NavigationBar extends HBox {
    public Button home;
    public Button kBase;
    public Button notifs;
    public Button testHub;

    public NavigationBar() {
        home = new Button("Home");
        kBase = new Button("Knowledge base");
        notifs = new Button("Notifications");
        testHub = new Button("Testing hub");
        getChildren().addAll(home, kBase, notifs, testHub);
    }
}
