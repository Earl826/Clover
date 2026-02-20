package com.group32.sexual_health_app.controllers;

import com.group32.sexual_health_app.models.TestingKit;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AdminTestDashboardController {
    private List<TestingKit> allKits = new ArrayList<>();

    @FXML private TextField testSearch;
    @FXML private ListView<String> testListView;

    public void initialize() {
        //Get tests from database
        testListView.setOnMouseClicked(event -> {
            String selectedTitle = testListView.getSelectionModel().getSelectedItem();
            if (selectedTitle != null) {
                TestingKit selectedKit = allKits.stream()
                        .filter(k -> k.getID().toString().equals(selectedTitle))
                        .findFirst()
                        .orElse(null);

                if (selectedKit != null) {
                    try {
                        openTestKitView(selectedKit);
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }

    public void openTestKitView(TestingKit kit) throws IOException {

    }
}
