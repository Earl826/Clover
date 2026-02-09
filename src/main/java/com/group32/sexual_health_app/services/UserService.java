package com.group32.sexual_health_app.services;

import com.google.gson.Gson;
import javafx.scene.effect.GaussianBlur;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserService {

    // singleton instance
    private static UserService instance;

    public static UserService getInstance(){
        if (instance == null){
            instance = new UserService();
        }
        return instance;
    }

    Gson gson = new Gson();
    private static final Logger LOGGER = Logger.getLogger(UserService.class.getName());

    public static String PROJECT_URL;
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
                LOGGER.info("Configuration loaded successfully.");
            }
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Error loading configuration", ex);
        }
    }

    private final HttpClient client = HttpClient.newHttpClient();

    private UserService() {}

    // TODO : use session key instead of anon key
    private HttpRequest.Builder getBaseRequest(String endPoint) {
        return HttpRequest.newBuilder()
                .uri(URI.create(PROJECT_URL + endPoint))
                .header("apikey", API_KEY)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Accept-Profile", "app");
    }

    public CompletableFuture<HttpResponse<String>> getUserByEmail(String email) {
        String endPoint = "/user?email=eq." + email + "&select=*";

        HttpRequest request = getBaseRequest(endPoint).GET().build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString());
    }

}
