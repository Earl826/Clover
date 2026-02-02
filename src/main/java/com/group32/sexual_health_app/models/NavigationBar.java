package com.group32.sexual_health_app.models;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;

public class NavigationBar extends HBox {
    private Button home;
    private Button kBase;
    private Button notifs;
    private Button testHub;

    public NavigationBar() {
        home = new Button("Home");
        kBase = new Button("Knowledge base");
        notifs = new Button("Notifications");
        testHub = new Button("Testing hub");
        getChildren().addAll(home, kBase, notifs, testHub);
    }
}
