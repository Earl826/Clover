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

        if (!email.contains("@")){
            email = getEmailFromUsername(email);
            if (email == null){
                LOGGER.log(Level.WARNING, "Username not found");
                return false;
            }
        }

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

                String address = metadata.get("address").getAsString();



                User user = new User(id, "", firstName, lastName, email, isAdmin, isGuest, address);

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


    private String getEmailFromUsername(String username) {
        JsonObject body = new JsonObject();
        body.addProperty("p_username", username);

        HttpRequest request = getBaseRequest("/rpc/get_email_by_username", "public")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 && response.body() != null && !response.body().isEmpty()) {
                return response.body().replaceAll("^\"|\"$", "");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error fetching email for username: " + username, e);
        }
        return null;
    }

    public boolean sendPasswordResetEmail(String email) {
        JsonObject body = new JsonObject();
        body.addProperty("email", email);

        HttpRequest request = getAuthRequest("/recover")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                LOGGER.info("Recovery email sent to: " + email);
                return true;
            } else {
                LOGGER.warning("Failed to send recovery email: " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error sending recovery email", e);
            return false;
        }
    }

    public boolean verifyRecoveryCode(String email, String code) {
        JsonObject body = new JsonObject();
        body.addProperty("type", "recovery");
        body.addProperty("email", email);
        body.addProperty("token", code);

        HttpRequest request = getAuthRequest("/verify")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                JsonObject jsonResponse = gson.fromJson(response.body(), JsonObject.class);
                String token = jsonResponse.get("access_token").getAsString();

                JsonObject userJson = jsonResponse.getAsJsonObject("user");
                UUID id = UUID.fromString(userJson.get("id").getAsString());

                User temporaryUser = new User(id, "", "", "", email, false, false, "");
                UserSession.initialize(token, temporaryUser);

                LOGGER.info("Recovery code verified successfully.");
                return true;
            } else {
                LOGGER.warning("Invalid recovery code: " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error verifying code", e);
            return false;
        }
    }

    public boolean updatePassword(String newPassword) {

        if (UserSession.getInstance() == null || UserSession.getInstance().getAuthToken() == null) {
            return false;
        }

        JsonObject body = new JsonObject();
        body.addProperty("password", newPassword);

        HttpRequest request = getAuthRequest("/user")
                .PUT(HttpRequest.BodyPublishers.ofString(body.toString()))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 200) {
                LOGGER.info("Password updated successfully.");
                return true;
            } else {
                LOGGER.warning("Failed to update password: " + response.body());
                return false;
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Network error updating password", e);
            return false;
        }
    }

}
