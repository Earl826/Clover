package com.group32.sexual_health_app;

import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.services.TestKitService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import jdk.incubator.vector.VectorOperators;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

public class SexualHealthApp extends Application {
    @Override
    public void start(Stage stage) throws IOException, ExecutionException, InterruptedException {
        FXMLLoader fxmlLoader = new FXMLLoader(SexualHealthApp.class.getResource("admin-test-dashboard-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 335, 720);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();

        TestKitService testKitService = TestKitService.getInstance();
        for (TestingKit t : testKitService.getTestKits().get()){
            System.out.println(t.getTestType());
        }


    }

    public static void main(String[] args) {
        launch();
    }
}