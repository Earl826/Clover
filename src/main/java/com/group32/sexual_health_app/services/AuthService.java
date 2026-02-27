package com.group32.sexual_health_app.services;

import java.io.IOException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.logging.Level;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;


public class AuthService extends BaseService{

    // singleton instance
    private static AuthService instance;


    public static AuthService getInstance(){
        if (instance == null){
            instance = new AuthService();
        }
        return instance;
    }

    private AuthService() {}


    /***
     * Logs in a user using email and password.
     * Initializes the UserSession with the logged-in user and their access token.
     * @return Boolean indicating login success or failure.
     */
    public boolean login(String email, String password){

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        HttpRequest request = getAuthRequest("/token?grant_type=password")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                JsonObject jsonResponse = new Gson().fromJson(response.body(), JsonObject.class);
                String token = jsonResponse.get("access_token").getAsString();

                JsonObject userJson = jsonResponse.getAsJsonObject("user");
                JsonObject metadata = userJson.getAsJsonObject("user_metadata");

                String firstName = metadata.get("first_name").getAsString();
                String lastName = metadata.get("last_name").getAsString();
                Boolean isAdmin = metadata.get("is_ad").getAsBoolean();
                Boolean isGuest = metadata.get("is_guest").getAsBoolean();
                UUID id = UUID.fromString(userJson.get("id").getAsString());

                // TODO : FIX THIS ADDRESSES NOT IN METADATA

                //String address = metadata.get("address").getAsString();

                User user = new User(id, "", firstName, lastName, email, isAdmin, isGuest, null);

                UserSession.initialize(token, user);

                LOGGER.info("Logged in " + firstName + " " + lastName + ": " + token);

                return true;
            }
            else{
                LOGGER.log(Level.INFO, "Failed to log in: " + response.statusCode());
            }


            // TODO : add error handling for specific login errors


        } catch (IOException | InterruptedException e) {
            LOGGER.log(Level.SEVERE, e.getMessage());
            return false;
        }

        return false;
    }

    /***
     * Signs up a user with their details.
     * Stores new user in the database
     * @return Boolean indicating success of sign up.
     */
    public boolean signUp(String email, String password, String username, String firstName, String lastName, String sexuality, String gender, String address, Boolean isGuest, Boolean isAdmin){

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);


        JsonObject data = new JsonObject();
        data.addProperty("username", username);
        data.addProperty("first_name", firstName);
        data.addProperty("last_name", lastName);
        data.addProperty("sexuality", sexuality);
        data.addProperty("gender", gender);
        data.addProperty("address", address);
        data.addProperty("is_ad", isAdmin);
        data.addProperty("is_guest", isGuest);

        body.add("data", data);

        HttpRequest request = getAuthRequest("/signup")
                .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(body)))
                .build();

        // TODO : initialise session after sign up
        // TODO : add proper error handling for different sign up errors
        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200){
                LOGGER.info("Signed up: " + firstName + " " + lastName);
            }
            else{
                LOGGER.info("Failed to sign up: " + response.statusCode());
            }
            return response.statusCode() == 200;
        }
        catch (Exception e){
            LOGGER.log(Level.SEVERE, e.getMessage());
            return false;
        }
    }


}
