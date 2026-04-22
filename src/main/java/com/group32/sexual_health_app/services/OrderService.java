package com.group32.sexual_health_app.services;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.Order;
import com.group32.sexual_health_app.models.Tag;
import com.group32.sexual_health_app.models.TestingKit;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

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

        try {
            HttpRequest request = getBaseRequest("/rpc/upsert_order", "public")
                    .POST(HttpRequest.BodyPublishers.ofString(order_data.toString()))
                    .build();

            HttpResponse<String> response = client.sendAsync(request, HttpResponse.BodyHandlers.ofString()).get();
            LOGGER.info("Upserted order: " + response.body());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, e.getMessage(), e);
        }

    }

    public CompletableFuture<ArrayList<Order>> getAllOrders() {
        HttpRequest request = getBaseRequest("/order_json_view?select=*").GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {

                        ArrayList<Order> orders = new ArrayList<>();

                        JsonArray jsonArray = gson.fromJson(response.body(), JsonArray.class);
                        for (JsonElement jsonElement : jsonArray) {
                            JsonObject data = jsonElement.getAsJsonObject();
                            JsonElement order_data = data.get("order_data");
                            orders.add(gson.fromJson(order_data, Order.class));
                        }
                        return orders;
                    }
                    LOGGER.warning("Failed to retrieve orders from DB: " + response.statusCode());
                    return new ArrayList<Order>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new ArrayList<>();
                });
    }

    public CompletableFuture<ArrayList<Order>> getOrderByUserId(UUID userId) {
        HttpRequest request = getBaseRequest("/order_json_view?select=*&user_id=eq." + userId.toString()).GET().build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {

                        ArrayList<Order> orders = new ArrayList<>();

                        JsonArray jsonArray = gson.fromJson(response.body(), JsonArray.class);
                        for (JsonElement jsonElement : jsonArray) {
                            JsonObject data = jsonElement.getAsJsonObject();
                            JsonElement order_data = data.get("order_data");
                            orders.add(gson.fromJson(order_data, Order.class));
                        }
                        LOGGER.info("Retrieved orders from DB: " + orders.size());
                        return orders;
                    }
                    LOGGER.warning("Failed to retrieve orders from DB: " + response.statusCode());
                    return new ArrayList<Order>();
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, ex.getMessage(), ex);
                    return new ArrayList<>();
                });
    }


    public boolean updateStatus(Integer orderId, String status) {


        JsonObject data = new JsonObject();
        data.addProperty("status", status);

        HttpRequest request = getBaseRequest("/order?order_id=eq." + orderId).method("PATCH", HttpRequest.BodyPublishers.ofString(data.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                LOGGER.info("Order status updated successfully.");
                return true;
            } else {
                LOGGER.warning("Failed to update order status: " + response.statusCode() + " - " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error updating order status", e);
            return false;
        }
    }

    public boolean updateResult(Integer orderId, String result) {


        JsonObject data = new JsonObject();
        data.addProperty("result", result);

        HttpRequest request = getBaseRequest("/order?order_id=eq." + orderId).method("PATCH", HttpRequest.BodyPublishers.ofString(data.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                LOGGER.info("Order result updated successfully.");
                return true;
            } else {
                LOGGER.warning("Failed to update order result: " + response.statusCode() + " - " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error updating order result", e);
            return false;
        }
    }

    public CompletableFuture<Order> getOrderById(Integer orderId) {
        HttpRequest request = getBaseRequest("/order_json_view?select=*&order_id=eq." + orderId).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        JsonArray jsonArray = gson.fromJson(response.body(), JsonArray.class);
                        if (!jsonArray.isEmpty()) {
                            JsonObject data = jsonArray.get(0).getAsJsonObject();
                            JsonElement order_data = data.get("order_data");
                            return gson.fromJson(order_data, Order.class);
                        }
                    }
                    return null;
                }).exceptionally(ex -> {
                    LOGGER.log(Level.SEVERE, "Network error fetching order by ID", ex);
                    return null;
                });
    }


}
