package com.group32.sexual_health_app.services;

import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Article;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.TestingKit;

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
        upsertTestKit(new TestingKit(6,"larry", "doe"));
    }

    public static TestKitService getInstance() {
        if (instance == null) {
            instance = new TestKitService();
        }
        return instance;
    }

    public CompletableFuture<List<TestingKit>> getTestKits() {
        HttpRequest request = getBaseRequest("/test_kit?select=*").GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        TestingKit[] TestingKitArray = gson.fromJson(response.body(), TestingKit[].class);
                        LOGGER.info("Retrieved test kits from DB: " + TestingKitArray.length);
                        return Arrays.asList(TestingKitArray);
                    }
                    else {
                        LOGGER.warning("Failed to retrieve test kits from DB: " + response.statusCode());
                    }
                    return new ArrayList<TestingKit>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new  ArrayList<>();
                });
    }

    public void upsertTestKit(TestingKit t) {
        String body = gson.toJson(t);
        JsonObject kit_data = new JsonObject();
        kit_data.add("kit_data", gson.fromJson(body, JsonObject.class));

        try{
            HttpRequest request = getBaseRequest("/rpc/upsert_kit")
                    .POST(HttpRequest.BodyPublishers.ofString(kit_data.toString()))
                    .build();

            HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
            LOGGER.info("Upserted kit: " + response.body());
        }
        catch(Exception e){
            LOGGER.log(Level.SEVERE, e.getMessage(), e);
        }

    }


}