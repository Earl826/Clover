package com.group32.sexual_health_app.services;

import com.google.gson.JsonObject;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;

import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.logging.Level;

public class UserService extends BaseService{

    // singleton instance
    private static UserService instance;

    public static UserService getInstance(){
        if (instance == null){
            instance = new UserService();
        }
        return instance;
    }

    private UserService() {}


    public boolean updateUserAddress(String address) {
        User user = UserSession.getInstance().getUser();

        JsonObject body = new JsonObject();
        body.addProperty("address", address);

        JsonObject jsonObject = new JsonObject();
        jsonObject.add("data", body);

        if (user == null || user.isGuest()) {
            return false;
        }

        HttpRequest request = getAuthRequest("/user").PUT(HttpRequest.BodyPublishers.ofString(jsonObject.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                LOGGER.info("Address updated successfully.");
                UserSession.getInstance().getUser().setAddress(address);
                return true;
            } else {
                LOGGER.warning("Failed to update address: " + response.statusCode() + " - " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error updating address", e);
            return false;
        }
    }

    public boolean deleteAccount() {
        User user = UserSession.getInstance().getUser();
        if (user == null || user.isGuest()) return false;
        HttpRequest request = getBaseRequest("/rpc/delete_user_account", "public").POST(HttpRequest.BodyPublishers.noBody()).build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                LOGGER.info("Account successfully deleted.");
                return true;
            } else {
                LOGGER.warning("Failed to delete account: " + response.statusCode());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error deleting account", e);
            return false;
        }
    }
}
