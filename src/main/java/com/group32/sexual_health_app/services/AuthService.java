package com.group32.sexual_health_app.services;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.group32.sexual_health_app.models.User;
import com.group32.sexual_health_app.utils.UserSession;


public class AuthService {

    // singleton instance
    private static AuthService instance;

    private static final Logger LOGGER = Logger.getLogger(AuthService.class.getName());

    public static AuthService getInstance(){
        if (instance == null){
            instance = new AuthService();
        }
        return instance;
    }


    private AuthService() {
        login("1@2.3", "password");
    }

    public static String PROJECT_URL;
    public static String AUTH_URL;
    public static String API_KEY;

    static {
        Properties props = new Properties();
        try (InputStream input = KnowledgeBaseService.class.getResourceAsStream("/config.properties")) {
            if (input == null) {
                LOGGER.log(Level.SEVERE, "Sorry, unable to find config.properties");
                PROJECT_URL = "";
                API_KEY = "";
            } else {
                props.load(input);
                PROJECT_URL = props.getProperty("supabase.url");
                API_KEY = props.getProperty("supabase.key");
                AUTH_URL = props.getProperty("supabase.auth");
                LOGGER.info("Configuration loaded successfully.");
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error loading configuration", ex);
        }
    }

    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36";
    private final HttpClient client = HttpClient.newHttpClient();


    private HttpRequest.Builder getBaseRequest(String endPoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(PROJECT_URL + endPoint))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Accept-Profile", "app");
    }

    public boolean login(String email, String password){

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AUTH_URL + "/token?grant_type=password"))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .header("User-Agent", USER_AGENT)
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

                User user = new User(id, "", firstName, lastName, email, isAdmin, isGuest);

                UserSession.initialize(token, user);

                LOGGER.info("Logged in " + firstName + " " + lastName + ": " + token);
                //UserSession.initialize(token, new User());

                return true;
            }
            else{
                System.out.println(response.body());
            }


            // TODO : add error handling for specific login errors


        } catch (IOException | InterruptedException e) {
            System.out.println(e);
            return false;
        }

        return true;
    }

    public boolean signUp(String email, String password, String firstName, String lastName, Boolean isGuest, Boolean isAdmin){

        JsonObject body = new JsonObject();
        body.addProperty("email", email);
        body.addProperty("password", password);


        JsonObject data = new JsonObject();
        data.addProperty("first_name", firstName);
        data.addProperty("last_name", lastName);
        data.addProperty("is_ad", isAdmin);
        data.addProperty("is_guest", isGuest);

        body.add("data", data);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AUTH_URL + "/signup"))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .header("User-Agent", USER_AGENT)
                .header("Accept", "*/*")
                .POST(HttpRequest.BodyPublishers.ofString(new Gson().toJson(body)))
                .build();

        // TODO : initialise session after sign up
        // TODO : add proper error handling for different sign up errors
        try{
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            System.out.println(response);
            System.out.println(response.body());
            return response.statusCode() == 200;
        }
        catch (Exception e){
            System.out.println("signup failed");
            return false;
        }
    }


}
