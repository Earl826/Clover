package com.group32.sexual_health_app.services;

import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.TestingKit;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;

public class OrderService extends BaseService {

    private static OrderService instance;

    private OrderService() {
    }

    public static OrderService getInstance() {
        if (instance == null) {
            instance = new OrderService();
        }
        return instance;
    }

    public void upsertOrder(Order order) {
        String body = gson.toJson(order);
        JsonObject order_data = new JsonObject();
        order_data.add("order_data", gson.fromJson(body, JsonObject.class));

        try{
            HttpRequest request = getBaseRequest("/rpc/upsert_order")
                    .POST(HttpRequest.BodyPublishers.ofString(order_data.toString()))
                    .build();

            HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
            LOGGER.info("Upserted order: " + response.body());
        }
        catch(Exception e){
            LOGGER.log(Level.SEVERE, e.getMessage(), e);
        }

    }



}
