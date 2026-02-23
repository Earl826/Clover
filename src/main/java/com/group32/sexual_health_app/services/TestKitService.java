package com.group32.sexual_health_app.services;

import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.TestKit;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

public class TestKitService extends BaseService {

    private static TestKitService instance;

    private TestKitService() {
    }

    public static TestKitService getInstance() {
        if (instance == null) {
            instance = new TestKitService();
        }
        return instance;
    }

    public CompletableFuture<List<TestKit>> getTestKits() {
        HttpRequest request = getBaseRequest("/test_kit?select=*").GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        TestKit[] testKitArray = gson.fromJson(response.body(), TestKit[].class);
                        LOGGER.info("Retrieved test kits from DB: " + testKitArray.length);
                        return Arrays.asList(testKitArray);
                    }
                    else {
                        LOGGER.warning("Failed to retrieve test kits from DB: " + response.statusCode());
                    }
                    return new ArrayList<TestKit>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new  ArrayList<>();
                });
    }


}